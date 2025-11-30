package xyz.seeagain.seeagainbackend.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 地点评价VO
 */
@Data
public class PlaceReviewVO {

    /**
     * 评价ID
     */
    private Long reviewId;

    /**
     * 地点ID
     */
    private Long placeId;

    /**
     * 用户信息
     */
    private Long userId;
    private String userName;
    private String userAvatar;

    /**
     * 评分
     */
    private Integer score;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片JSON字符串
     */
    private String images;

    /**
     * 时间信息
     */
    private LocalDateTime createTime;
    private String createTimeStr; // 格式化后的时间字符串
}
