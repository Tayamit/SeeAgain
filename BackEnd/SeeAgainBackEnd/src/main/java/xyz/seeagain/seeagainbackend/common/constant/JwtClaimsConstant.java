package xyz.seeagain.seeagainbackend.common.constant;

/**
 * JWT Claims 常量定义
 * 对应 RFC 7519（JWT 官方规范）
 */
public class JwtClaimsConstant {

    /** 主题（Subject，通常存放 userId） */
    public static final String SUBJECT = "sub";

    /** 签发时间（Issued At） */
    public static final String ISSUED_AT = "iat";

    /** 过期时间（Expiration Time） */
    public static final String EXPIRATION = "exp";

    /** 角色 / 身份标识（自定义 Claim） */
    public static final String ROLE = "role";

    /** 登录来源（可选，如 WX_MINI / ADMIN） */
    public static final String LOGIN_TYPE = "loginType";


    private JwtClaimsConstant() {
        // 防止实例化
    }
}
