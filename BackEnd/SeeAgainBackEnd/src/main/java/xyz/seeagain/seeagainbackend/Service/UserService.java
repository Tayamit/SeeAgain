package xyz.seeagain.seeagainbackend.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.seeagain.seeagainbackend.pojo.dto.UserDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.User;
import xyz.seeagain.seeagainbackend.pojo.vo.UserVO;

public interface UserService extends IService<User>{

    // ==================== 用户相关方法 ====================
    /**
     * 用户登录(用户名/密码)
     * @param userDTO
     * @return
     */
    UserVO userLogin(UserDTO userDTO);

    /**
     * 用户注册
     * @param userDTO
     */
    void register(UserDTO userDTO);

    /**
     * 获取用户信息
     * @param userId
     * @return
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新用户信息(昵称、头像、简介等)
     * @param userDTO
     */
    void updateUserInfo(UserDTO userDTO);

    /**
     * 修改密码
     * @param userId
     * @param oldPassword
     * @param newPassword
     */
    void updatePassword(Long userId, String oldPassword, String newPassword);
}