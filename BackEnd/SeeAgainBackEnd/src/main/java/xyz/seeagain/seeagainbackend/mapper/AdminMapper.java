package xyz.seeagain.seeagainbackend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;

@Mapper
public interface AdminMapper {
    @Select("select * from see_again.admin where username = #{username}")
    Admin getByUsername(String username);
}
