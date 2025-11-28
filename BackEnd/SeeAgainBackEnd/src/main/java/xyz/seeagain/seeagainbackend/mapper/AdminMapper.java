package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import xyz.seeagain.seeagainbackend.pojo.dto.AdminPageQueryDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Admin;

/**
 * 管理员 Mapper 接口
 * 继承 MyBatis-Plus 提供的 BaseMapper，获得通用 CRUD 方法：
 *  - insert
 *  - deleteById / deleteBatchIds
 *  - updateById
 *  - selectById / selectList / selectPage
 */
// 改用Mybatis-plus 简化SQL的书写
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {

    // 一般 CRUD 不需要再写方法，有特殊复杂 SQL 再补充
    // eg 带索引的联表多表查询


}
