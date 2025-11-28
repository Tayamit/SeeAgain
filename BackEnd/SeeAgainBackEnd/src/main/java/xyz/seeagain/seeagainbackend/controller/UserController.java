package xyz.seeagain.seeagainbackend.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.seeagain.seeagainbackend.Service.UserService;
import xyz.seeagain.seeagainbackend.common.result.Result;
import xyz.seeagain.seeagainbackend.pojo.dto.UserDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.UserVO;

@RestController
@RequestMapping("/user/user")    // 前一个user代表用户端，后一个user代表修改的是user表
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     * @param userDTO
     * @return
     */
    @PostMapping("/login")
    public Result<UserVO> login(@RequestBody UserDTO userDTO) {
        log.info("用户登录: {}", userDTO.getUsername());
        UserVO userVO = userService.userLogin(userDTO);
        return Result.success(userVO);
    }

    /**
     * 用户注册
     * @param userDTO
     * @return
     */
    @PostMapping("/register")
    public Result register(@RequestBody UserDTO userDTO) {
        log.info("用户注册: {}", userDTO.getUsername());
        userService.register(userDTO);
        return Result.success();
    }

    /**
     * 获取当前用户信息
     * @param userId 从token中获取或前端传入
     * @return
     */
    @GetMapping("/info")
    public Result<UserVO> getUserInfo(@RequestParam Long userId) {
        log.info("获取用户信息: userId={}", userId);
        UserVO userVO = userService.getUserInfo(userId);
        return Result.success(userVO);
    }

    /**
     * 更新用户信息(支持部分更新)
     * 可更新字段:昵称、头像、个人简介
     * @param userDTO
     * @return
     */
    @PutMapping("/update")
    public Result updateUserInfo(@RequestBody UserDTO userDTO) {
        log.info("更新用户信息: userId={}", userDTO.getUserId());
        userService.updateUserInfo(userDTO);
        return Result.success();
    }

    /**
     * 修改密码
     * @param userDTO 需包含userId、oldPassword、newPassword
     * @return
     */
    @PutMapping("/password")
    public Result updatePassword(@RequestBody UserDTO userDTO) {
        log.info("修改密码: userId={}", userDTO.getUserId());
        userService.updatePassword(
                userDTO.getUserId(),
                userDTO.getOldPassword(),
                userDTO.getNewPassword()
        );
        return Result.success();
    }
}
