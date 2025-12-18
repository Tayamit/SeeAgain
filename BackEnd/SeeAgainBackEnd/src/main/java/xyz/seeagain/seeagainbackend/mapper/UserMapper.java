package xyz.seeagain.seeagainbackend.mapper;

import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminPageQueryDTO;
import xyz.seeagain.seeagainbackend.pojo.dto.UserLoginDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;
import xyz.seeagain.seeagainbackend.pojo.entity.User;

import java.util.List;

@Mapper
public interface UserMapper {

    /**
     * 根据用户名获取管理员信息
     * @param username
     * @return
     */
    @Select("select * from see_again.admin where username = #{username}")
    Admin getAdminByUsername(String username);

    /**
     * 根据管理员ID获取权限等级
     * @param currentAdminId
     * @return
     */
    @Select("select permission_level from see_again.admin where admin_id = #{currentAdminId}")
    Integer getPermissionLevelById(Integer currentAdminId);

    /**
     * 批量删除管理员
     * @param deleteAdminIds
     */
    void deleteByAdminIds(List<Integer> deleteAdminIds);

    /**
     * 添加管理员
     * @param admin
     */
    @Insert("insert into see_again.admin(admin_id, username, password, permission_level) values(#{name}, #{username}, #{password}, #{permissionLevel})")
    void addAdmin(Admin admin);

    /**
     * 修改管理员信息
     * @param admin
     */
    @Update("update see_again.admin set name = #{name}, username = #{username}, password = #{password}, permission_level = #{permissionLevel} where admin_id = #{adminId}")
    void editAdmin(Admin admin);

    /**
     * 根据管理员ID获取管理员信息
     * @param adminId
     * @return
     */
    @Select("select * from see_again.admin where admin_id = #{adminId}")
    Admin getAdminById(Integer adminId);

    /**
     * 管理员分页查询
     * @param adminPageQueryDTO
     * @return
     */
    Page<Admin> pageQuery(AdminPageQueryDTO adminPageQueryDTO);

    @Select("select * from see_again.user where openid = #{openid}")
    User selectByOpenid(String openid);
}
