package xyz.seeagain.seeagainbackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.seeagain.seeagainbackend.Service.PlaceReviewService;
import xyz.seeagain.seeagainbackend.pojo.dto.PlaceReviewDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.PlaceReviewVO;
import xyz.seeagain.seeagainbackend.common.result.Result;

/**
 * 地点评价Controller
 */
@RestController
@RequestMapping("/place/review")
@Slf4j
public class PlaceReviewController {

    @Autowired
    private PlaceReviewService placeReviewService;

    /**
     * 创建评价
     */
    @PostMapping("/create")
    public Result createReview(@RequestBody PlaceReviewDTO reviewDTO) {
        log.info("创建评价: placeId={}", reviewDTO.getPlaceId());
        placeReviewService.createReview(reviewDTO);
        return Result.success();
    }

    /**
     * 获取评价列表
     */
    @GetMapping("/list")
    public Result<IPage<PlaceReviewVO>> getReviewList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam Long placeId) {
        
        Page<PlaceReviewVO> pageParam = new Page<>(page, size);
        IPage<PlaceReviewVO> result = placeReviewService.getReviewList(pageParam, placeId);
        return Result.success(result);
    }
}
