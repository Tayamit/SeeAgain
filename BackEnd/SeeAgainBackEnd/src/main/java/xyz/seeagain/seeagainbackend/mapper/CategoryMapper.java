package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import xyz.seeagain.seeagainbackend.pojo.entity.Category;
import xyz.seeagain.seeagainbackend.pojo.vo.CategoryVO;

import java.util.List;

/**
 * 分类Mapper接口
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 查询所有启用的分类（按排序顺序）
     */
    List<CategoryVO> selectEnabledCategories();
}
