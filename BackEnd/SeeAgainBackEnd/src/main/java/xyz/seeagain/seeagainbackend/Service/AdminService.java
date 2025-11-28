package xyz.seeagain.seeagainbackend.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import xyz.seeagain.seeagainbackend.common.result.PageResult;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminDTO;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminPageQueryDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;
import xyz.seeagain.seeagainbackend.pojo.vo.AdminVO;

import java.util.List;

public interface AdminService extends IService<Admin> {

    /**
     * 管理员登录
     * @param adminDTO
     * @return
     */
    AdminVO login(AdminDTO adminDTO);

    /**
     * 批量删除管理员，需要权限
     * @return
     */
    void deleteBatch(List<Integer> deleteAdminIds);

    /**
     * 添加管理员
     * @param adminDTO
     */
    void addAdmin(AdminDTO adminDTO);

    /**
     * 修改管理员信息
     * @param adminDTO
     */
    void editAdmin(AdminDTO adminDTO);

    /**
     * 获取所有管理员信息
     * @return
     */
    PageResult pageQuery(AdminPageQueryDTO adminPageQueryDTO);
}
