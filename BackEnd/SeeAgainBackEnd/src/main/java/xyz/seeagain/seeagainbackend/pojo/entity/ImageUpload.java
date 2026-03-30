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
 * 图片上传记录实体类
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("image_upload")
public class ImageUpload {

    /**
     * 上传记录ID，主键
     */
    @TableId(value = "upload_id", type = IdType.AUTO)
    private Long uploadId;

    /**
     * 原始文件名
     */
    private String originalFilename;

    /**
     * 存储文件名（唯一，防止重名冲突）
     */
    private String storedFilename;

    /**
     * 文件存储路径
     */
    private String filePath;

    /**
     * 结果图片路径（盲文图片）
     */
    private String resultImagePath;

    /**
     * 普通文本识别结果
     */
    private String resultText;

    /**
     * 盲文识别结果
     */
    private String resultBraille;

    /**
     * 上传用户ID（可选）
     */
    private Long userId;

    /**
     * 处理状态：0处理中，1处理成功，2处理失败
     */
    private Integer status;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
