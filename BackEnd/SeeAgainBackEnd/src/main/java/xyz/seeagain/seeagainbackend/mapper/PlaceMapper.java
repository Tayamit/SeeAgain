package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import xyz.seeagain.seeagainbackend.pojo.entity.Place;
import xyz.seeagain.seeagainbackend.pojo.vo.PlaceVO;

import java.util.List;

/**
 * 地点Mapper接口
 */
@Mapper
public interface PlaceMapper extends BaseMapper<Place> {

    /**
     * 分页查询地点列表（带创建者信息）
     */
    IPage<PlaceVO> selectPlacePage(Page<PlaceVO> page, 
                                   @Param("city") String city,
                                   @Param("keyword") String keyword,
                                   @Param("hasRamp") Boolean hasRamp,
                                   @Param("hasBraille") Boolean hasBraille);

    /**
     * 根据ID查询地点详情（带创建者信息）
     */
    PlaceVO selectPlaceById(@Param("placeId") Long placeId);

    /**
     * 更新地点评分
     */
    int updateScore(@Param("placeId") Long placeId, @Param("score") java.math.BigDecimal score, @Param("reviewCount") Integer reviewCount);

    /**
     * 获取推荐地点
     */
    List<PlaceVO> selectRecommendedPlaces(@Param("limit") Integer limit);

    /**
     * 根据位置附近查询地点
     */
    List<PlaceVO> selectNearbyPlaces(@Param("latitude") java.math.BigDecimal latitude,
                                     @Param("longitude") java.math.BigDecimal longitude,
                                     @Param("radius") Double radius);
}
