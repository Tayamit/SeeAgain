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
    // 用户登录验证码
    private String loginCode;
    // 手机号获取验证码
    private String phoneCode;
    // 用户昵称
    private String nickName;
    // 用户头像
    private String avatar;
}


