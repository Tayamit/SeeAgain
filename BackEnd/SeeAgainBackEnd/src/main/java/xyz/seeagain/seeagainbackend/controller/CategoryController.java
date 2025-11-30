package xyz.seeagain.seeagainbackend.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.seeagain.seeagainbackend.Service.CategoryService;
import xyz.seeagain.seeagainbackend.pojo.vo.CategoryVO;
import xyz.seeagain.seeagainbackend.common.result.Result;

import java.util.List;

/**
 * 分类Controller
 */
@RestController
@RequestMapping("/category")
@Slf4j
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取所有分类
     */
    @GetMapping("/list")
    public Result<List<CategoryVO>> getCategoryList() {
        log.info("获取分类列表");
        List<CategoryVO> categories = categoryService.getEnabledCategories();
        return Result.success(categories);
    }
}
