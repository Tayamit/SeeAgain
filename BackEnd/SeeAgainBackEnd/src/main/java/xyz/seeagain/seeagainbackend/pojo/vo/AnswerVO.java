package xyz.seeagain.seeagainbackend.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 回答VO
 */
@Data
public class AnswerVO {

    /**
     * 回答ID
     */
    private Long answerId;

    /**
     * 问题ID
     */
    private Long questionId;

    /**
     * 作者信息
     */
    private String authorName;
    private String authorAvatar;
    private Long authorId;

    /**
     * 回答内容
     */
    private String content;

    /**
     * 统计信息
     */
    private Integer likes;

    /**
     * 状态信息
     */
    private Integer isAccepted;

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
