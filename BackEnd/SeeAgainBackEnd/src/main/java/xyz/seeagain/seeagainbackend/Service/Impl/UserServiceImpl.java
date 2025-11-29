package xyz.seeagain.seeagainbackend.Service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import xyz.seeagain.seeagainbackend.Service.UserService;
import xyz.seeagain.seeagainbackend.common.constant.JwtClaimsConstant;
import xyz.seeagain.seeagainbackend.common.constant.MessageConstant;
import xyz.seeagain.seeagainbackend.common.exception.AccountNotFoundException;
import xyz.seeagain.seeagainbackend.common.exception.PasswordErrorException;
import xyz.seeagain.seeagainbackend.common.exception.RepeatedUserException;
import xyz.seeagain.seeagainbackend.common.properties.JwtProperties;
import xyz.seeagain.seeagainbackend.common.utils.JwtUtil;
import xyz.seeagain.seeagainbackend.mapper.UserMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.UserDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.User;
import xyz.seeagain.seeagainbackend.pojo.vo.UserVO;

import java.util.HashMap;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
        implements UserService {

    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private UserMapper userMapper;

    /**
     * 用户登录(用户名/密码)
     *
     * @param userDTO
     * @return
     */
    @Override
    @Transactional
    public UserVO userLogin(UserDTO userDTO) {
        // 1.参数验证
        if (userDTO == null || !StringUtils.hasText(userDTO.getUsername()) 
                || !StringUtils.hasText(userDTO.getPassword())) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }

        String username = userDTO.getUsername();
        String password = userDTO.getPassword();

        // 2.根据用户名查询用户记录
        User user = lambdaQuery()
                .eq(User::getUsername, username)
                .one();

        // 3.校验账号是否存在
        if (user == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // 4.使用md5加密并校验密码
        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        // 5.生成JWT令牌
        HashMap<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, Long.valueOf(user.getUserId()));
        claims.put(JwtClaimsConstant.NAME, user.getName());
        claims.put(JwtClaimsConstant.USERNAME, user.getUsername());
        String jwt = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);

        // 6.封装VO对象并返回
        UserVO userVO = UserVO.builder()
                .userId((int) user.getUserId())
                .name(user.getName())
                .username(user.getUsername())
                .email(user.getMail())
                .token(jwt)
                .build();
        return userVO;
    }


    /**
     * 用户注册
     *
     * @param userDTO
     */
    @Override
    @Transactional
    public void register(UserDTO userDTO) {
        // 1.参数验证
        if (userDTO == null || !StringUtils.hasText(userDTO.getUsername()) 
                || !StringUtils.hasText(userDTO.getPassword())) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }

        // 2.判断用户名是否重复
        long count = lambdaQuery()
                .eq(User::getUsername, userDTO.getUsername())
                .count();
        if (count > 0) {
            throw new RepeatedUserException(MessageConstant.USERNAME_EXISTS);
        }

        // 3.判断邮箱是否重复(如果提供了邮箱)
        if (StringUtils.hasText(userDTO.getMail())) {
            count = lambdaQuery()
                    .eq(User::getMail, userDTO.getMail())
                    .count();
            if (count > 0) {
                throw new RepeatedUserException("邮箱已被注册");
            }
        }

        // 4.创建用户对象
        User user = User.builder()
                .name(StringUtils.hasText(userDTO.getName()) ? userDTO.getName() : userDTO.getUsername())
                .username(userDTO.getUsername())
                .password(DigestUtils.md5DigestAsHex(userDTO.getPassword().getBytes()))
                .mail(userDTO.getMail())
                .avatar(userDTO.getAvatar())
                .profile(userDTO.getProfile())
                .build();

        // 5.保存到数据库
        save(user);
    }



    /**
     * 获取用户信息
     *
     * @param userId
     * @return
     */
    @Override
    public UserVO getUserInfo(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID无效");
        }

        User user = getById(userId);
        if (user == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        return UserVO.builder()
                .userId((int) user.getUserId())
                .name(user.getName())
                .username(user.getUsername())
                .email(user.getMail())
                .build();
    }

    /**
     * 更新用户信息(昵称、头像、简介等)
     *
     * @param userDTO
     */
    @Override
    @Transactional
    public void updateUserInfo(UserDTO userDTO) {
        if (userDTO == null || userDTO.getUserId() == null) {
            throw new IllegalArgumentException("用户信息不完整");
        }

        User user = getById(userDTO.getUserId());
        if (user == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // 更新允许修改的字段(只更新非空字段)
        boolean needUpdate = false;
        if (StringUtils.hasText(userDTO.getName())) {
            user.setName(userDTO.getName());
            needUpdate = true;
        }
        if (StringUtils.hasText(userDTO.getAvatar())) {
            user.setAvatar(userDTO.getAvatar());
            needUpdate = true;
        }
        if (userDTO.getProfile() != null) { // 允许设置为空字符串
            user.setProfile(userDTO.getProfile());
            needUpdate = true;
        }

        if (needUpdate) {
            updateById(user);
        }
    }

    /**
     * 修改密码
     *
     * @param userId
     * @param oldPassword
     * @param newPassword
     */
    @Override
    @Transactional
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        // 参数验证
        if (userId == null || !StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new IllegalArgumentException("参数不能为空");
        }

        if (oldPassword.equals(newPassword)) {
            throw new IllegalArgumentException("新密码不能与旧密码相同");
        }

        User user = getById(userId);
        if (user == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // 验证旧密码
        String encryptedOldPassword = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!encryptedOldPassword.equals(user.getPassword())) {
            throw new PasswordErrorException("原密码错误");
        }

        // 更新新密码
        String encryptedNewPassword = DigestUtils.md5DigestAsHex(newPassword.getBytes());
        user.setPassword(encryptedNewPassword);
        updateById(user);
    }
}
