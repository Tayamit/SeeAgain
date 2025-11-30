package xyz.seeagain.seeagainbackend.pojo.vo;

import lombok.Data;

/**
 * 分类VO
 */
@Data
public class CategoryVO {

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 图标名称
     */
    private String icon;

    /**
     * 排序顺序
     */
    private Integer sortOrder;
}
