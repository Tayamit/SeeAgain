package xyz.seeagain.seeagainbackend.Service.Impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import xyz.seeagain.seeagainbackend.Service.PlaceReviewService;
import xyz.seeagain.seeagainbackend.mapper.PlaceMapper;
import xyz.seeagain.seeagainbackend.mapper.PlaceReviewMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.PlaceReviewDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.PlaceReview;
import xyz.seeagain.seeagainbackend.pojo.vo.PlaceReviewVO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 地点评价Service实现类
 */
@Service
@Slf4j
public class PlaceReviewServiceImpl implements PlaceReviewService {

    @Autowired
    private PlaceReviewMapper placeReviewMapper;

    @Autowired
    private PlaceMapper placeMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void createReview(PlaceReviewDTO reviewDTO) {
        PlaceReview review = new PlaceReview();
        BeanUtils.copyProperties(reviewDTO, review);
        
        // 处理图片
        if (reviewDTO.getImages() != null && !reviewDTO.getImages().isEmpty()) {
            try {
                review.setImages(objectMapper.writeValueAsString(reviewDTO.getImages()));
            } catch (JsonProcessingException e) {
                log.error("图片序列化失败", e);
                review.setImages("[]");
            }
        } else {
            review.setImages("[]");
        }
        
        // 设置默认值
        review.setStatus(1);
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());
        
        placeReviewMapper.insert(review);
        
        // 更新地点评分
        updatePlaceScore(reviewDTO.getPlaceId());
        
        log.info("创建评价成功: {}", review.getReviewId());
    }

    @Override
    public IPage<PlaceReviewVO> getReviewList(Page<PlaceReviewVO> page, Long placeId) {
        IPage<PlaceReviewVO> result = placeReviewMapper.selectReviewPage(page, placeId);
        
        // 格式化时间
        result.getRecords().forEach(this::formatTime);
        
        return result;
    }

    @Override
    public PlaceReviewVO getReviewById(Long reviewId) {
        PlaceReviewVO reviewVO = placeReviewMapper.selectReviewById(reviewId);
        if (reviewVO != null) {
            formatTime(reviewVO);
        }
        return reviewVO;
    }

    /**
     * 更新地点评分
     */
    private void updatePlaceScore(Long placeId) {
        // 获取该地点所有评价的平均分
        Page<PlaceReviewVO> page = new Page<>(1, 1000);
        IPage<PlaceReviewVO> reviews = placeReviewMapper.selectReviewPage(page, placeId);
        
        if (reviews.getRecords().isEmpty()) {
            return;
        }
        
        // 计算平均分
        double avgScore = reviews.getRecords().stream()
                .mapToInt(PlaceReviewVO::getScore)
                .average()
                .orElse(0.0);
        
        BigDecimal score = BigDecimal.valueOf(avgScore).setScale(1, RoundingMode.HALF_UP);
        int reviewCount = (int) reviews.getTotal();
        
        placeMapper.updateScore(placeId, score, reviewCount);
        log.info("更新地点{}评分: {}, 评价数: {}", placeId, score, reviewCount);
    }

    /**
     * 格式化时间
     */
    private void formatTime(PlaceReviewVO reviewVO) {
        if (reviewVO.getCreateTime() != null) {
            reviewVO.setCreateTimeStr(reviewVO.getCreateTime().format(DATE_TIME_FORMATTER));
        }
    }
}
