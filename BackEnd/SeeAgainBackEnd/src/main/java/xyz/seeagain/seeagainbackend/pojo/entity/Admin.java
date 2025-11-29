package xyz.seeagain.seeagainbackend.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 管理员实体类
 * 用于表示系统中的管理员用户信息
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Admin {
    @TableId(value = "admin_id", type = IdType.AUTO)
    private Integer adminId;
    /** 管理员姓名 */
    private String name;
    /** 管理员用户名 */
    private String username;
    /** 管理员密码 */
    private String password;
    /** 权限等级 */
    private Integer permissionLevel;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
    /** 创建人ID */
    private Integer createUser;
    /** 更新人ID */
    private Integer updateUser;
}
