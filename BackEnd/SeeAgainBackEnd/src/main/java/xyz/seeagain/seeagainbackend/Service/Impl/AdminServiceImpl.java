package xyz.seeagain.seeagainbackend.Service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import xyz.seeagain.seeagainbackend.Service.AdminService;
import xyz.seeagain.seeagainbackend.common.constant.MessageConstant;
import xyz.seeagain.seeagainbackend.common.exception.AccountNotFoundException;
import xyz.seeagain.seeagainbackend.common.exception.PasswordErrorException;
import xyz.seeagain.seeagainbackend.mapper.AdminMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminMapper adminMapper;

    /**
     * 管理员登录
     * @param adminDTO
     * @return
     */
    public Admin login(AdminDTO adminDTO) {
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

        return admin;
    }
}
