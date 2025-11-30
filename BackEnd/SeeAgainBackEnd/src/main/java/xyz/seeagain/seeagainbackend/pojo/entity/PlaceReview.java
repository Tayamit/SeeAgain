package xyz.seeagain.seeagainbackend.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 地点评价实体类
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("place_review")
public class PlaceReview {

    /**
     * 评价ID，主键
     */
    @TableId(value = "review_id", type = IdType.AUTO)
    private Long reviewId;

    /**
     * 地点ID
     */
    private Long placeId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 评分（1-5）
     */
    private Integer score;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片，JSON格式存储URL数组
     */
    private String images;

    /**
     * 状态：1正常，0删除
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
