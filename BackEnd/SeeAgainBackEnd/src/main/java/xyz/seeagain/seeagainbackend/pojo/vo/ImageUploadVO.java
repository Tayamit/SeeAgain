package xyz.seeagain.seeagainbackend.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图片上传结果VO
 */
@Data
public class ImageUploadVO {

    /**
     * 上传记录ID
     */
    private Long uploadId;

    /**
     * 原始文件名
     */
    private String originalFilename;

    /**
     * 上传后的图片URL
     */
    private String imageUrl;

    /**
     * 盲文图片URL
     */
    private String resultImageUrl;

    /**
     * 普通文本识别结果
     */
    private String resultText;

    /**
     * 盲文识别结果
     */
    private String resultBraille;

    /**
     * 处理状态：0处理中，1处理成功，2处理失败
     */
    private Integer status;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 上传时间
     */
    private LocalDateTime createTime;
}
