package xyz.seeagain.seeagainbackend.pojo.dto;

import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 地点评价DTO
 */
@Data
public class PlaceReviewDTO {

    /**
     * 评价ID
     */
    private Long reviewId;

    /**
     * 地点ID
     */
    @NotNull(message = "地点ID不能为空")
    private Long placeId;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 评分（1-5）
     */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低为1分")
    @Max(value = 5, message = "评分最高为5分")
    private Integer score;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片URL列表
     */
    private List<String> images;
}
