package xyz.seeagain.seeagainbackend.mapper;

import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminPageQueryDTO;
import xyz.seeagain.seeagainbackend.pojo.dto.UserLoginDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;
import xyz.seeagain.seeagainbackend.pojo.entity.User;

import java.util.List;

@Mapper
public interface UserMapper {

    void insert(User user);

    @Select("select * from user where open_id = #{openid}")
    User selectByOpenid(String openId);

    @Select("select * from user where user_id = #{userId}")
    User selectByUserId(Long userId);

    void update(User user);         //Alt+Enter生成xml语句
}
