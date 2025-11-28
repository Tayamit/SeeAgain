package xyz.seeagain.seeagainbackend.Service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import xyz.seeagain.seeagainbackend.Service.AdminService;
import xyz.seeagain.seeagainbackend.common.constant.JwtClaimsConstant;
import xyz.seeagain.seeagainbackend.common.constant.MessageConstant;
import xyz.seeagain.seeagainbackend.common.context.BaseContext;
import xyz.seeagain.seeagainbackend.common.exception.AccountNotFoundException;
import xyz.seeagain.seeagainbackend.common.exception.InsufficientPermissionException;
import xyz.seeagain.seeagainbackend.common.exception.PasswordErrorException;
import xyz.seeagain.seeagainbackend.common.exception.RepeatedUserException;
import xyz.seeagain.seeagainbackend.common.properties.JwtProperties;
import xyz.seeagain.seeagainbackend.common.result.PageResult;
import xyz.seeagain.seeagainbackend.common.utils.JwtUtil;
import xyz.seeagain.seeagainbackend.mapper.AdminMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminPageQueryDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;
import xyz.seeagain.seeagainbackend.pojo.vo.AdminVO;

import java.util.HashMap;
import java.util.List;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin>
        implements AdminService {

    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private AdminMapper adminMapper;

    /**
     * 管理员登录
     *
     * @param adminDTO
     * @return
     */
    @Override
    @Transactional
    public AdminVO login(AdminDTO adminDTO) {
        //  1.解析DTO对象
        String username = adminDTO.getUsername();
        String password = adminDTO.getPassword();
        //  2.利用username查找admin对象(同步mybatis—plus)
        //  根据用户名查询管理员记录（使用 MyBatis-Plus 的 Lambda 查询）
        Admin admin = lambdaQuery()
                .eq(Admin::getUsername, username)
                .one();

        password = DigestUtils.md5DigestAsHex(password.getBytes());       //使用md5加密
        //  4.比对查询上来的admin对象与后端接受的是否一致
        // 校验账号是否存在
        if (admin == null) {        //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        // 校验密码是否正确
        if (!password.equals(admin.getPassword())) {        //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }
        // 进行jwt签名--查询结果一致
        HashMap<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.ADMIN_ID, admin.getAdminId());
        claims.put(JwtClaimsConstant.NAME, admin.getName());
        claims.put(JwtClaimsConstant.USERNAME, admin.getUsername());
        String jwt = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);
        // 封装vo对象并返回
        AdminVO adminVO = AdminVO.builder()
                .adminId(admin.getAdminId())
                .name(admin.getName())
                .username(admin.getUsername())
                .token(jwt)
                .build();
        return adminVO;
    }


    /**
     * 批量删除管理员用户
     *
     * @param deleteAdminIds 需要删除的管理员用户ID列表
     */
    @Transactional
    public void deleteBatch(List<Integer> deleteAdminIds) {
        //1.获取当前管理员ID
        Integer currentAdminId = BaseContext.getCurrentId();
        //2.获取当前管理员权限
        Admin currentAdmin = getById(currentAdminId);
        if (currentAdmin == null || currentAdmin.getPermissionLevel() == null) {
            throw new InsufficientPermissionException(MessageConstant.INSUFFICIENT_PERMISSIONS);
        }
        //3.判断当前管理员权限,1为超级管理员,2为普通管理员
        if (currentAdmin.getPermissionLevel() != 1) {
            throw new InsufficientPermissionException(MessageConstant.INSUFFICIENT_PERMISSIONS);
        }

        // 4. 调用 MyBatis-Plus 提供的批量删除方法
        removeBatchByIds(deleteAdminIds);
    }

    /**
     * 添加管理员用户
     *
     * @param adminDTO 需要添加的管理员用户信息
     */
    @Override
    @Transactional
    public void addAdmin(AdminDTO adminDTO) {
        //1.获取当前管理员ID
        Integer currentAdminId = BaseContext.getCurrentId();
        //2.获取当前管理员权限
        Admin currentAdmin = getById(currentAdminId);
        //3.判断当前管理员权限,1为超级管理员,2为普通管理员(做了一个数据校验)
        if (currentAdmin == null || currentAdmin.getPermissionLevel() == null
                || currentAdmin.getPermissionLevel() != 1) {
            throw new InsufficientPermissionException(MessageConstant.INSUFFICIENT_PERMISSIONS);
        }

        // 判断用户名是否重复
        long count = lambdaQuery()
                .eq(Admin::getUsername, adminDTO.getUsername())
                .count();
        if (count > 0) {
            throw new RepeatedUserException(MessageConstant.USERNAME_EXISTS);
        }

        Admin admin = Admin.builder()
                .name(adminDTO.getName())
                .username(adminDTO.getUsername())
                .password(DigestUtils.md5DigestAsHex(adminDTO.getPassword().getBytes()))
                .permissionLevel(adminDTO.getPermissionLevel())
                .build();
        // 调用 MyBatis-Plus 的保存方法
        save(admin);
    }

    /**
     * 修改管理员用户信息 当前版本：仅超级管理员可修改任何人
     *
     * @param adminDTO 需要修改的管理员用户信息
     */
    @Transactional
    public void editAdmin(AdminDTO adminDTO) {
        //1.获取当前管理员ID
        Integer currentAdminId = BaseContext.getCurrentId();
        //2.获取当前管理员权限
        Admin currentAdmin = getById(currentAdminId);
        if (currentAdmin == null || currentAdmin.getPermissionLevel() == null
                || currentAdmin.getPermissionLevel() != 1) {
            throw new InsufficientPermissionException(MessageConstant.INSUFFICIENT_PERMISSIONS);
        }
        // TODO 细化权限判断，实现超级管理员对其他管理员的编辑，以及普通管理员对自己的编辑，但是不允许普通管理员对超级管理员进行编辑
        //3.判断当前管理员权限,1为超级管理员,2为普通管理员
        Admin originAccount = getById(adminDTO.getAdminId());
        if (originAccount == null) {
            throw new RepeatedUserException(MessageConstant.USER_NOT_FOUND);
        }

        // 如果修改了 username，需要判断是否与其他账号重复
        String newUsername = adminDTO.getUsername();
        if (!originAccount.getUsername().equals(newUsername)) {
            long count = lambdaQuery()
                    .eq(Admin::getUsername, newUsername)
                    .ne(Admin::getAdminId, originAccount.getAdminId())
                    .count();
            if (count > 0) {
                throw new RepeatedUserException(MessageConstant.USERNAME_EXISTS);
            }
        }

        Admin admin = Admin.builder()
                .adminId(originAccount.getAdminId())  // 不允许改 ID
                .name(adminDTO.getName())
                .username(newUsername)
                .password(DigestUtils.md5DigestAsHex(adminDTO.getPassword().getBytes()))
                .permissionLevel(adminDTO.getPermissionLevel())
                .build();
        // 更新id
        updateById(admin);
    }

    /**
     * 管理员分页查询
     *
     * @param adminPageQueryDTO 管理员分页查询参数
     * @return 管理员分页查询结果
     */
    @Override
    @Transactional
    public PageResult pageQuery(AdminPageQueryDTO adminPageQueryDTO) {
        // 处理分页参数的默认值（防止 null）
        long current = adminPageQueryDTO.getPage() == null ? 1L : adminPageQueryDTO.getPage();
        long size = adminPageQueryDTO.getPageSize() == null ? 10L : adminPageQueryDTO.getPageSize();

        Page<Admin> page = new Page<>(current, size);

        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();

        // 姓名模糊查询
        if (StringUtils.hasText(adminPageQueryDTO.getName())) {
            wrapper.like(Admin::getName, adminPageQueryDTO.getName());
        }

        // 用户名模糊查询
        if (StringUtils.hasText(adminPageQueryDTO.getUsername())) {
            wrapper.like(Admin::getUsername, adminPageQueryDTO.getUsername());
        }

        // 权限等级精确查询
        if (adminPageQueryDTO.getPermissionLevel() != null) {
            wrapper.eq(Admin::getPermissionLevel, adminPageQueryDTO.getPermissionLevel());
        }

        // 按 adminId 倒序
        wrapper.orderByDesc(Admin::getAdminId);
        //执行分页查询
        IPage<Admin> result = adminMapper.selectPage(page, wrapper);

        return new PageResult((int) result.getTotal(), result.getRecords());


    }
}