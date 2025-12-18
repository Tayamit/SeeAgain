package xyz.seeagain.seeagainbackend.controller.user;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xyz.seeagain.seeagainbackend.Service.UserService;
import xyz.seeagain.seeagainbackend.common.properties.JwtProperties;
import xyz.seeagain.seeagainbackend.common.result.Result;
import xyz.seeagain.seeagainbackend.common.utils.JwtUtil;
import xyz.seeagain.seeagainbackend.mapper.UserMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.UserLoginDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.User;
import xyz.seeagain.seeagainbackend.pojo.vo.UserVO;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private WxMaService wxMaService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private JwtProperties jwtProperties;
    /**
     * 用户登录 --小程序端
     * @param userLoginDTO
     * @return
     */
    @GetMapping(("/wx/login"))
    public Result<UserVO> Login(@RequestBody UserLoginDTO userLoginDTO) throws WxErrorException {
        //微信换身份
        WxMaJscode2SessionResult session = wxMaService.getUserService().getSessionInfo(userLoginDTO.getCode());
        String openid = session.getOpenid();
        String sessionKey = session.getSessionKey();
        //查用户
        User user = userMapper.selectByOpenid(openid);
        //用户不存在--创建一个用户
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            userMapper.insert(user);
        }
        //下发 token
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getUserId());
        String jwt = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);
        return Result.success(userVO);
    }
}
