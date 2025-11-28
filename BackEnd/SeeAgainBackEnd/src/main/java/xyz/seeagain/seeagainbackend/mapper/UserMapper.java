package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import xyz.seeagain.seeagainbackend.pojo.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 一般 CRUD 不需要再写方法，有特殊复杂 SQL 再补充
    // eg 带索引的联表多表查询

}
