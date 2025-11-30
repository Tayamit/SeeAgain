package xyz.seeagain.seeagainbackend.Service;

import xyz.seeagain.seeagainbackend.pojo.vo.CategoryVO;

import java.util.List;

/**
 * 分类Service接口
 */
public interface CategoryService {

    /**
     * 获取所有启用的分类
     */
    List<CategoryVO> getEnabledCategories();
}
