package xyz.seeagain.seeagainbackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.seeagain.seeagainbackend.Service.PlaceService;
import xyz.seeagain.seeagainbackend.pojo.dto.PlaceDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.PlaceVO;
import xyz.seeagain.seeagainbackend.common.result.Result;

import java.math.BigDecimal;
import java.util.List;

/**
 * 地点Controller
 */
@RestController
@RequestMapping("/place")
@Slf4j
public class PlaceController {

    @Autowired
    private PlaceService placeService;

    /**
     * 创建地点
     */
    @PostMapping("/create")
    public Result createPlace(@RequestBody PlaceDTO placeDTO) {
        log.info("创建地点: {}", placeDTO.getName());
        placeService.createPlace(placeDTO);
        return Result.success();
    }

    /**
     * 获取地点列表
     */
    @GetMapping("/list")
    public Result<IPage<PlaceVO>> getPlaceList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean hasRamp,
            @RequestParam(required = false) Boolean hasBraille) {
        
        Page<PlaceVO> pageParam = new Page<>(page, size);
        IPage<PlaceVO> result = placeService.getPlaceList(pageParam, city, keyword, hasRamp, hasBraille);
        return Result.success(result);
    }

    /**
     * 获取地点详情
     */
    @GetMapping("/detail")
    public Result<PlaceVO> getPlaceDetail(@RequestParam Long placeId) {
        log.info("获取地点详情: placeId={}", placeId);
        PlaceVO placeVO = placeService.getPlaceById(placeId);
        return Result.success(placeVO);
    }

    /**
     * 获取推荐地点
     */
    @GetMapping("/recommended")
    public Result<List<PlaceVO>> getRecommendedPlaces(@RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取推荐地点: limit={}", limit);
        List<PlaceVO> places = placeService.getRecommendedPlaces(limit);
        return Result.success(places);
    }

    /**
     * 获取附近地点
     */
    @GetMapping("/nearby")
    public Result<List<PlaceVO>> getNearbyPlaces(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "5.0") Double radius) {
        log.info("获取附近地点: lat={}, lng={}, radius={}", latitude, longitude, radius);
        List<PlaceVO> places = placeService.getNearbyPlaces(latitude, longitude, radius);
        return Result.success(places);
    }
}
