package xyz.seeagain.seeagainbackend.controller.user;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.HttpRequestHandler;
import org.springframework.web.bind.annotation.*;
import xyz.seeagain.seeagainbackend.Service.UserService;
import xyz.seeagain.seeagainbackend.common.constant.JwtClaimsConstant;
import xyz.seeagain.seeagainbackend.common.context.BaseContext;
import xyz.seeagain.seeagainbackend.common.properties.JwtProperties;
import xyz.seeagain.seeagainbackend.common.result.Result;
import xyz.seeagain.seeagainbackend.common.utils.JwtUtil;
import xyz.seeagain.seeagainbackend.enums.UserRole;
import xyz.seeagain.seeagainbackend.mapper.UserMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.UserLoginDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.User;
import xyz.seeagain.seeagainbackend.pojo.vo.UserVO;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user/user")
@Slf4j
public class
UserController {
    @Autowired
    private WxMaService wxMaService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 微信登录,下发token令牌，返回用户信息
     * @param userLoginDTO 微信登录码
     * @return
     */
    @PostMapping(("/wx/login"))
    public Result<UserVO> Login(@RequestBody UserLoginDTO userLoginDTO) throws WxErrorException {
        log.info("微信登录，用户信息：{}", userLoginDTO);
        //微信换身份
        WxMaJscode2SessionResult session = wxMaService.getUserService().getSessionInfo(userLoginDTO.getLoginCode());
        String openid = session.getOpenid();
        //查用户
        User user = userMapper.selectByOpenid(openid);
        //创建用户VO
        UserVO userVO = new UserVO();
        userVO.setIsNewUser(false);
        //用户不存在--创建一个用户
        if (user == null) {
            userVO.setIsNewUser(true);
            user = new User();
            user.setOpenId(openid);
            user.setStatus(0);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.insert(user);
        }
        //封装tokenBody
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.SUBJECT, user.getUserId().toString());
        claims.put(JwtClaimsConstant.ISSUED_AT, String.valueOf(System.currentTimeMillis()));
        claims.put(JwtClaimsConstant.EXPIRATION, String.valueOf(System.currentTimeMillis() + jwtProperties.getTtl()));
        claims.put(JwtClaimsConstant.ROLE, UserRole.USER.getCode().toString());
        //创建jwt
        String jwt = JwtUtil.createJWT(jwtProperties.getSecretKey(), jwtProperties.getTtl(), claims);
        //封装VO
        userVO.setUserId(user.getUserId());
        userVO.setToken(jwt);
        userVO.setRole(UserRole.USER.getCode());
        return Result.success(userVO);
    }

    /**
     * 完善用户信息--当新用户登录时，没有完善信息，只能访问一些简单页面，不能访问其他页面，需要完善信息
     * @param userLoginDTO
     * @return
     */
    @PostMapping("/wx/completeUserInfo")
    public Result completeUserInfo(@RequestBody UserLoginDTO userLoginDTO) throws WxErrorException {
        //获取用户手机号
        String phoneNumber = wxMaService.getUserService()
                .getPhoneNumber(userLoginDTO.getPhoneCode()).getPhoneNumber();
        //获取用户信息
        Long id = BaseContext.getId();
        User user = userMapper.selectByUserId(id);
        //更新用户数据
        user.setNickname(userLoginDTO.getNickName());       //头像和昵称不需要session_key
        user.setAvatar(userLoginDTO.getAvatar());
        user.setPhone(phoneNumber);                     //用户手机号需要后端通过接口获取
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
        return Result.success();
    }
}
