package xyz.seeagain.seeagainbackend.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * SeeAgain 配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "seeagain")
public class SeeAgainProperties {

    private Upload upload = new Upload();
    private Jwt jwt = new Jwt();

    @Data
    public static class Upload {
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

    @Data
    public static class Jwt {
        private String adminSecretKey;
        private Long adminTtl;
        private String adminTokenName;
        private String userSecretKey;
        private String userTokenName;
        private Long userTtl;
    }
}
