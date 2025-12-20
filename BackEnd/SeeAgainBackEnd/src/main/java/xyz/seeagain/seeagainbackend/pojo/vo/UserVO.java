package xyz.seeagain.seeagainbackend.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户视图对象
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserVO {

    private Long userId;

    private String token;

    private String role;

    /** 是否是新用户（前端可引导完善资料） */
    private Boolean isNewUser;

    /** 用户昵称（后续通过 getUserProfile 获取） */
    private String nickname;

    /** 头像 */
    private String avatar;
}
