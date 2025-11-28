package xyz.seeagain.seeagainbackend.pojo.dto;

import lombok.Data;

/**
 * 用户数据传输对象
 * 用于用户注册、登录、更新等操作
 */
@Data
public class UserDTO {
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 昵称,可修改
     */
    private String name;

    /**
     * 用户名,不可修改,用于登录
     */
    private String username;

    /**
     * 密码,4-30 字符,必须包含数字和字母
     */
    private String password;

    /**
     * 头像路径,存储在阿里云OSS上的URL
     */
    private String avatar;

    /**
     * 邮箱地址,用于发送注册邮件
     */
    private String mail;

    /**
     * 微信登录的唯一标识符
     */
    private String openid;

    /**
     * 个人简介
     */
    private String profile;

    /**
     * 旧密码(用于修改密码时验证)
     */
    private String oldPassword;

    /**
     * 新密码(用于修改密码)
     */
    private String newPassword;

    /**
     * 邮箱验证码
     */
    private String emailCode;

}
