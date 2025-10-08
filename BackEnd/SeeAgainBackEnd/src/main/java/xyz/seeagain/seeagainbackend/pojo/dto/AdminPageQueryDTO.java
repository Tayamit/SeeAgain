package xyz.seeagain.seeagainbackend.pojo.dto;

import lombok.Data;

/**
 * 管理员页面查询数据传输对象
 * 用于封装管理员页面的查询条件和分页信息
 */
@Data
public class AdminPageQueryDTO {
    /**
     * 当前页码
     */
    private Integer page;

    /**
     * 每页显示记录数
     */
    private Integer pageSize;

    /**
     * 管理员姓名查询条件
     */
    private String name;

    /**
     * 管理员用户名查询条件
     */
    private String username;

    /**
     * 权限等级查询条件
     */
    private Integer permissionLevel;
}
