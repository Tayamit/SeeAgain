package xyz.seeagain.seeagainbackend.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 文件上传配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "seeagain.upload")
public class UploadProperties {

    /**
     * 文件上传基础路径（服务器本地路径）
     */
    private String basePath = "D:/SeeAgain/uploads";

    /**
     * 上传图片的HTTP访问路径前缀
     */
    private String imagePath = "/uploads/images";

    /**
     * 处理结果图片的HTTP访问路径前缀
     */
    private String resultPath = "/uploads/results";
}
