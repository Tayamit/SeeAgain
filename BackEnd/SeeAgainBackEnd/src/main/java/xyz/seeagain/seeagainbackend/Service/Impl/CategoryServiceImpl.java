package xyz.seeagain.seeagainbackend.Service.Impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import xyz.seeagain.seeagainbackend.Service.CategoryService;
import xyz.seeagain.seeagainbackend.mapper.CategoryMapper;
import xyz.seeagain.seeagainbackend.pojo.vo.CategoryVO;

import java.util.List;

/**
 * 分类Service实现类
 */
@Service
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<CategoryVO> getEnabledCategories() {
        return categoryMapper.selectEnabledCategories();
    }
}
