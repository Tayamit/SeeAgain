package xyz.seeagain.seeagainbackend.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户实体类
 * 用于表示系统中的用户信息
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginDTO {
    /**
     * 用户唯一标识符
     */
    private Integer userId;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 用户名（用于登录）
     */
    private String username;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 用户头像URL
     */
    private String avatar;

    /**
     * 用户邮箱
     */
    private String mail;

    /**
     * 微信openid（用于微信登录）
     */
    private String openid;

    /**
     * 用户个人简介
     */
    private String profile;
    /**
     * 登录验证码
     */
    private String code;
}

