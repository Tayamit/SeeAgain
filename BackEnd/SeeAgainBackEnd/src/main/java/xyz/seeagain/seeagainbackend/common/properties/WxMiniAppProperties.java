package xyz.seeagain.seeagainbackend.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "wx.miniapp")
@Data
public class WxMiniAppProperties {

    /**
     * 小程序appid
     */
    private String appid;
    /**
     * 小程序密钥
     */
    private String secret;

}
