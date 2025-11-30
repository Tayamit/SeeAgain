package xyz.seeagain.seeagainbackend.pojo.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 地点DTO
 */
@Data
public class PlaceDTO {

    /**
     * 地点ID
     */
    private Long placeId;

    /**
     * 地点名称
     */
    @NotBlank(message = "地点名称不能为空")
    private String name;

    /**
     * 详细地址
     */
    @NotBlank(message = "地址不能为空")
    private String address;

    /**
     * 所在城市
     */
    @NotBlank(message = "城市不能为空")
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
     * 标签列表
     */
    private List<String> tags;

    /**
     * 创建者ID
     */
    @NotNull(message = "创建者ID不能为空")
    private Long createdBy;

    /**
     * 是否有无障碍通道
     */
    private Boolean hasRamp;

    /**
     * 是否有盲文标识
     */
    private Boolean hasBraille;

    /**
     * 是否有升降梯
     */
    private Boolean hasElevator;

    /**
     * 是否有语音导航
     */
    private Boolean hasVoiceNavigation;

    /**
     * 是否有无障碍洗手间
     */
    private Boolean hasAccessibleRestroom;

    /**
     * 是否提供手语服务
     */
    private Boolean hasSignLanguage;
}
