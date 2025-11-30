package xyz.seeagain.seeagainbackend.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 地点VO
 */
@Data
public class PlaceVO {

    /**
     * 地点ID
     */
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
     * 经纬度
     */
    private BigDecimal latitude;
    private BigDecimal longitude;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 地点图片
     */
    private String image;

    /**
     * 地点描述
     */
    private String description;

    /**
     * 标签JSON字符串
     */
    private String tags;

    /**
     * 评分信息
     */
    private BigDecimal score;
    private Integer reviewCount;

    /**
     * 无障碍设施信息
     */
    private Boolean hasRamp;
    private Boolean hasBraille;
    private Boolean hasElevator;
    private Boolean hasVoiceNavigation;
    private Boolean hasAccessibleRestroom;
    private Boolean hasSignLanguage;

    /**
     * 创建者信息
     */
    private Long createdBy;
    private String creatorName;

    /**
     * 是否为当前用户收藏
     */
    private Boolean isCollected;
}
