package xyz.seeagain.seeagainbackend.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 用于表示系统中的用户信息
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

    /** 用户ID */
    private Long userId;

    /** 微信openid */
    private String openId;

    /** 用户昵称 */
    private String nickname;

    /** 用户头像URL */
    private String avatar;

    /** 用户手机号 */
    private String phone;

    /** 用户状态：0-正常，1-禁用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

}
