package xyz.seeagain.seeagainbackend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AdminMapper {
    @Select("select count(*) from see_again.admin where password = #{password} and username = #{username}")
    Integer login(String username,String password);
}
