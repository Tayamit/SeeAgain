package xyz.seeagain.seeagainbackend.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import xyz.seeagain.seeagainbackend.pojo.dto.PlaceDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.PlaceVO;

import java.util.List;

/**
 * 地点Service接口
 */
public interface PlaceService {

    /**
     * 创建地点
     */
    void createPlace(PlaceDTO placeDTO);

    /**
     * 分页查询地点列表
     */
    IPage<PlaceVO> getPlaceList(Page<PlaceVO> page, String city, String keyword, Boolean hasRamp, Boolean hasBraille);

    /**
     * 根据ID获取地点详情
     */
    PlaceVO getPlaceById(Long placeId);

    /**
     * 获取推荐地点
     */
    List<PlaceVO> getRecommendedPlaces(Integer limit);

    /**
     * 获取附近地点
     */
    List<PlaceVO> getNearbyPlaces(java.math.BigDecimal latitude, java.math.BigDecimal longitude, Double radius);
}
