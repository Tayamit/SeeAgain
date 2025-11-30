package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import xyz.seeagain.seeagainbackend.pojo.entity.PlaceReview;
import xyz.seeagain.seeagainbackend.pojo.vo.PlaceReviewVO;

import java.util.List;

/**
 * 地点评价Mapper接口
 */
@Mapper
public interface PlaceReviewMapper extends BaseMapper<PlaceReview> {

    /**
     * 分页查询地点评价列表（带用户信息）
     */
    IPage<PlaceReviewVO> selectReviewPage(Page<PlaceReviewVO> page, @Param("placeId") Long placeId);

    /**
     * 根据ID查询评价详情（带用户信息）
     */
    PlaceReviewVO selectReviewById(@Param("reviewId") Long reviewId);

    /**
     * 检查用户是否已评价该地点
     */
    PlaceReview selectByUserAndPlace(@Param("userId") Long userId, @Param("placeId") Long placeId);
}
