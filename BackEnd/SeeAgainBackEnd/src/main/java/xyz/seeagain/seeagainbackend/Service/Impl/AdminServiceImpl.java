package xyz.seeagain.seeagainbackend.Service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import xyz.seeagain.seeagainbackend.Service.AdminService;
import xyz.seeagain.seeagainbackend.common.constant.JwtClaimsConstant;
import xyz.seeagain.seeagainbackend.common.constant.MessageConstant;
import xyz.seeagain.seeagainbackend.common.exception.AccountNotFoundException;
import xyz.seeagain.seeagainbackend.common.exception.PasswordErrorException;
import xyz.seeagain.seeagainbackend.common.properties.JwtProperties;
import xyz.seeagain.seeagainbackend.common.utils.JwtUtil;
import xyz.seeagain.seeagainbackend.mapper.AdminMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;
import xyz.seeagain.seeagainbackend.pojo.vo.AdminVO;

import java.util.HashMap;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private JwtProperties  jwtProperties;
    @Autowired
    private AdminMapper adminMapper;

    /**
     * 管理员登录
     * @param adminDTO
     * @return
     */
    public AdminVO login(AdminDTO adminDTO) {
        //  1.接续DTO对象
        String username = adminDTO.getUsername();
        String password = adminDTO.getPassword();
        //  2.利用username查找admin对象
        Admin admin = adminMapper.getByUsername(username);

        password =  DigestUtils.md5DigestAsHex(password.getBytes());       //使用md5加密
        //  4.比对查询上来的admin对象与后端接受的是否一致
        if (admin == null) {        //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        if (!password.equals(admin.getPassword())) {        //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }
        // 进行jwt签名--查询结果一致
        HashMap<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.ADMIN_ID, admin.getAdminId());
        claims.put(JwtClaimsConstant.NAME, admin.getName());
        claims.put(JwtClaimsConstant.NAME, admin.getUsername());
        String jwt = JwtUtil.createJWT(jwtProperties.getAdminSecretKey(), jwtProperties.getAdminTtl(), claims);
        // 封装vo对象并返回
        AdminVO adminVO = AdminVO.builder()
                .adminId(admin.getAdminId())
                .name(admin.getName())
                .username(admin.getUsername())
                .token(jwt)
                .build();
        return adminVO;
    }
}
