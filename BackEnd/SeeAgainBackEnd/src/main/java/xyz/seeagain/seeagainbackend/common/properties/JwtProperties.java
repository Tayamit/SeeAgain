package xyz.seeagain.seeagainbackend.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "seeagain.jwt")
@Data
public class JwtProperties {

    /**
     * JWT 签名密钥
     */
    private String secretKey;

    /**
     * JWT 过期时间（毫秒）
     */
    private long ttl;

    /**
     * 请求头中 token 的名称
     */
    private String tokenName;
}
