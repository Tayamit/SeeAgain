package xyz.seeagain.seeagainbackend.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserVO {

    private Integer userId;    //主键值
    private String name;        //昵称
    private String username;    //用户名
    private String token;//jwt令牌
    private String email; //邮件

}
