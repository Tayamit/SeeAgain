//package xyz.seeagain.seeagainbackend.Service.Impl;
//
//import com.github.pagehelper.Page;
//import com.github.pagehelper.PageHelper;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.util.DigestUtils;
//import xyz.seeagain.seeagainbackend.Service.AdminService;
//import xyz.seeagain.seeagainbackend.Service.UserService;
//import xyz.seeagain.seeagainbackend.common.constant.JwtClaimsConstant;
//import xyz.seeagain.seeagainbackend.common.constant.MessageConstant;
//import xyz.seeagain.seeagainbackend.common.context.BaseContext;
//import xyz.seeagain.seeagainbackend.common.exception.AccountNotFoundException;
//import xyz.seeagain.seeagainbackend.common.exception.InsufficientPermissionException;
//import xyz.seeagain.seeagainbackend.common.exception.PasswordErrorException;
//import xyz.seeagain.seeagainbackend.common.exception.RepeatedUserException;
//import xyz.seeagain.seeagainbackend.common.properties.JwtProperties;
//import xyz.seeagain.seeagainbackend.common.result.PageResult;
//import xyz.seeagain.seeagainbackend.common.utils.JwtUtil;
//import xyz.seeagain.seeagainbackend.mapper.AdminMapper;
//import xyz.seeagain.seeagainbackend.mapper.UserMapper;
//import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
//import xyz.seeagain.seeagainbackend.pojo.dto.AdminPageQueryDTO;
//import xyz.seeagain.seeagainbackend.pojo.dto.UserLoginDTO;
//import xyz.seeagain.seeagainbackend.pojo.entity.Admin;
//import xyz.seeagain.seeagainbackend.pojo.vo.AdminVO;
//import xyz.seeagain.seeagainbackend.pojo.vo.UserVO;
//
//import java.util.HashMap;
//import java.util.List;
//
//@Service
//public class UserServiceImpl implements UserService {
//
//    @Autowired
//    private JwtProperties  jwtProperties;
//    @Autowired
//    private UserMapper userMapper;
//
//    @Transactional
//    public UserVO login(UserLoginDTO userLoginDTO) {
//        //  1.解析DTO对象
//        String username = adminDTO.getUsername();
//        String password = adminDTO.getPassword();
//        //  2.利用username查找admin对象
//        Admin admin = adminMapper.getAdminByUsername(username);
//
//        password =  DigestUtils.md5DigestAsHex(password.getBytes());       //使用md5加密
//        //  4.比对查询上来的admin对象与后端接受的是否一致
//        if (admin == null) {        //账号不存在
//            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
//        }
//        if (!password.equals(admin.getPassword())) {        //密码错误
//            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
//        }
//        // 进行jwt签名--查询结果一致
//        HashMap<String, Object> claims = new HashMap<>();
//        claims.put(JwtClaimsConstant.SUBJECT, admin.getAdminId());
//        claims.put(JwtClaimsConstant.NAME, admin.getName());
//        claims.put(JwtClaimsConstant.ISSUEDAT, admin.getUsername());
//        String jwt = JwtUtil.createJWT(jwtProperties.getAdminSecretKey(), jwtProperties.getAdminTtl(), claims);
//        // 封装vo对象并返回
//        AdminVO adminVO = AdminVO.builder()
//                .adminId(admin.getAdminId())
//                .name(admin.getName())
//                .username(admin.getUsername())
//                .token(jwt)
//                .build();
//        return adminVO;
//    }
//
//
//    /**
//     * 批量删除管理员用户
//     *
//     * @param deleteAdminIds 需要删除的管理员用户ID列表
//     */
//    @Transactional
//    public void deleteBatch(List<Integer> deleteAdminIds) {
//        //1.获取当前管理员ID
//        Integer currentAdminId = BaseContext.getCurrentId();
//        //2.获取当前管理员权限
//        Integer permissionLevel = adminMapper.getPermissionLevelById(currentAdminId);
//        //3.判断当前管理员权限,1为超级管理员,2为普通管理员
//        if (permissionLevel == 1) {
//            adminMapper.deleteByAdminIds(deleteAdminIds);
//        } else {
//            throw new InsufficientPermissionException(MessageConstant.INSUFFICIENT_PERMISSIONS);
//        }
//    }
//
//    /**
//     * 添加管理员用户
//     *
//     * @param adminDTO 需要添加的管理员用户信息
//     */
//    @Transactional
//    public void addAdmin(AdminDTO adminDTO) {
//        //1.获取当前管理员ID
//        Integer currentAdminId = BaseContext.getCurrentId();
//        //2.获取当前管理员权限
//        Integer permissionLevel = adminMapper.getPermissionLevelById(currentAdminId);
//        //3.判断当前管理员权限,1为超级管理员,2为普通管理员
//        if (permissionLevel == 1) {
//            // 4.避免添加重复的账号
//            if (adminMapper.getAdminByUsername(adminDTO.getUsername()) == null) {
//                Admin admin = Admin.builder()   //封装admin对象
//                        .name(adminDTO.getName())
//                        .username(adminDTO.getUsername())
//                        .password(DigestUtils.md5DigestAsHex(adminDTO.getPassword().getBytes()))
//                        .permissionLevel(adminDTO.getPermissionLevel())
//                        .build();
//                adminMapper.addAdmin(admin);
//            } else {
//                throw new RepeatedUserException(MessageConstant.USERNAME_EXISTS);
//            }
//        } else {
//            throw new InsufficientPermissionException(MessageConstant.INSUFFICIENT_PERMISSIONS);
//        }
//    }
//
//    /**
//     * 修改管理员用户信息
//     *
//     * @param adminDTO 需要修改的管理员用户信息
//     */
//    @Transactional
//    public void editAdmin(AdminDTO adminDTO) {
//        //1.获取当前管理员ID
//        Integer currentAdminId = BaseContext.getCurrentId();
//        //2.获取当前管理员权限
//        Integer permissionLevel = adminMapper.getPermissionLevelById(currentAdminId);
//        // TODO 细化权限判断，实现超级管理员对其他管理员的编辑，以及普通管理员对自己的编辑，但是不允许普通管理员对超级管理员进行编辑
//        //3.判断当前管理员权限,1为超级管理员,2为普通管理员
//        if (permissionLevel == 1) {
//            //4.判断原账号信息是否存在
//            Admin originAccount = adminMapper.getAdminById(adminDTO.getAdminId());        //username和adminId是唯一的，账号不存在则返回null
//            if (originAccount != null) {    //如果数据库中查到了账号
//                if (originAccount.getUsername().equals(adminDTO.getUsername())    //没改username
//                        || adminMapper.getAdminByUsername(adminDTO.getUsername()) == null   //要改username,且要改成的username在改之前的数据库中不存在
//                        //要改username,且要改成的username在改之前的数据库中存在,情况1.含有dto中username的是原记录，相当于没改，放行，情况2.含有dto中username的是其他记录，拦截
//                ) { //为了确保修改后，username和ID依然是唯一的，需要分类讨论
//                    //本次修改是否修改了username，如果修改了需要判断修改后的username是否和数据库中除自己以外的admin的username重复，重复不允许修改，若本次没修改username，则不需要判断，直接修改
//                    //5.修改原账号信息
//                    Admin admin = Admin.builder()   //封装admin对象
//                            .adminId(originAccount.getAdminId())        //id不允许修改
//                            .name(adminDTO.getName())
//                            .username(adminDTO.getUsername())
//                            .password(DigestUtils.md5DigestAsHex(adminDTO.getPassword().getBytes()))
//                            .permissionLevel(adminDTO.getPermissionLevel())
//                            .build();
//                    adminMapper.editAdmin(admin);
//                } else {
//                    throw new RepeatedUserException(MessageConstant.USERNAME_EXISTS);
//                }
//            } else {
//                throw new RepeatedUserException(MessageConstant.USER_NOT_FOUND);
//            }
//        } else {
//            throw new InsufficientPermissionException(MessageConstant.INSUFFICIENT_PERMISSIONS);
//        }
//    }
//
//    /**
//     * 管理员分页查询
//     *
//     * @param adminPageQueryDTO 管理员分页查询参数
//     * @return 管理员分页查询结果
//     */
//    public PageResult pageQuery(AdminPageQueryDTO adminPageQueryDTO) {
//        PageHelper.startPage(adminPageQueryDTO.getPage(), adminPageQueryDTO.getPageSize());
//        Page<Admin> page = adminMapper.pageQuery(adminPageQueryDTO);
//        return new PageResult(Integer.valueOf((int) page.getTotal()), page.getResult());
//    }
//
//}
