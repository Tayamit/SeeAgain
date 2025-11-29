package xyz.seeagain.seeagainbackend.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

     /** 用户ID，主键 */
  @TableId(value = "user_id", type = IdType.AUTO)
  private long userId;
    /** 昵称，可修改 */
  private String name;
    /** 用户名，不可修改，用于登录 */
  private String username;
    /** 密码，4-30 字符，必须包含数字和字母 */
  private String password;
    /** 头像路径，存储在阿里云OSS上的URL */
  private String avatar;
    /** 邮箱地址，用于发送注册邮件 */
  private String mail;
    /** 微信登录的唯一标识符 */
  private String openid;
    /** 个人简介 */
  private String profile;

}
