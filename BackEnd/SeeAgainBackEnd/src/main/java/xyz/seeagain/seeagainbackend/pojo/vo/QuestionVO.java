package xyz.seeagain.seeagainbackend.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 问题VO
 */
@Data
public class QuestionVO {

    /**
     * 问题ID
     */
    private Long questionId;

    /**
     * 问题标题
     */
    private String title;

    /**
     * 问题内容
     */
    private String content;

    /**
     * 作者信息
     */
    private String authorName;
    private String authorAvatar;
    private Long authorId;

    /**
     * 分类信息
     */
    private Long categoryId;
    private String categoryName;

    /**
     * 标签JSON字符串
     */
    private String tags;

    /**
     * 统计信息
     */
    private Integer views;
    private Integer likes;
    private Integer answers;

    /**
     * 状态信息
     */
    private Integer isSolved;
    private Long acceptedAnswerId;

    /**
     * 时间信息
     */
    private LocalDateTime createTime;
    private String createTimeStr; // 格式化后的时间字符串

    /**
     * 是否为当前用户点赞
     */
    private Boolean isLiked;
}
