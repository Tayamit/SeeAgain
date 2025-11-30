package xyz.seeagain.seeagainbackend.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 地点实体类
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("place")
public class Place {

    /**
     * 地点ID，主键
     */
    @TableId(value = "place_id", type = IdType.AUTO)
    private Long placeId;

    /**
     * 地点名称
     */
    private String name;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 所在城市
     */
    private String city;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 地点图片URL
     */
    private String image;

    /**
     * 地点描述
     */
    private String description;

    /**
     * 标签，JSON格式存储
     */
    private String tags;

    /**
     * 评分（0.0-5.0）
     */
    private BigDecimal score;

    /**
     * 评价数量
     */
    private Integer reviewCount;

    /**
     * 是否有无障碍通道：0无，1有
     */
    private Integer hasRamp;

    /**
     * 是否有盲文标识：0无，1有
     */
    private Integer hasBraille;

    /**
     * 是否有升降梯：0无，1有
     */
    private Integer hasElevator;

    /**
     * 是否有语音导航：0无，1有
     */
    private Integer hasVoiceNavigation;

    /**
     * 是否有无障碍洗手间：0无，1有
     */
    private Integer hasAccessibleRestroom;

    /**
     * 是否提供手语服务：0无，1有
     */
    private Integer hasSignLanguage;

    /**
     * 状态：1正常，0删除
     */
    private Integer status;

    /**
     * 创建者ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
