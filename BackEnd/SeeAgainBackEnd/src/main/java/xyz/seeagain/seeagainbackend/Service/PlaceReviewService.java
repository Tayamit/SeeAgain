package xyz.seeagain.seeagainbackend.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import xyz.seeagain.seeagainbackend.pojo.dto.PlaceReviewDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.PlaceReviewVO;

/**
 * 地点评价Service接口
 */
public interface PlaceReviewService {

    /**
     * 创建评价
     */
    void createReview(PlaceReviewDTO reviewDTO);

    /**
     * 分页查询地点评价列表
     */
    IPage<PlaceReviewVO> getReviewList(Page<PlaceReviewVO> page, Long placeId);

    /**
     * 根据ID获取评价详情
     */
    PlaceReviewVO getReviewById(Long reviewId);
}
