package xyz.seeagain.seeagainbackend.Service.Impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import xyz.seeagain.seeagainbackend.Service.PlaceService;
import xyz.seeagain.seeagainbackend.mapper.PlaceMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.PlaceDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Place;
import xyz.seeagain.seeagainbackend.pojo.vo.PlaceVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 地点Service实现类
 */
@Service
@Slf4j
public class PlaceServiceImpl implements PlaceService {

    @Autowired
    private PlaceMapper placeMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void createPlace(PlaceDTO placeDTO) {
        Place place = new Place();
        BeanUtils.copyProperties(placeDTO, place);
        
        // 处理标签
        if (placeDTO.getTags() != null && !placeDTO.getTags().isEmpty()) {
            try {
                place.setTags(objectMapper.writeValueAsString(placeDTO.getTags()));
            } catch (JsonProcessingException e) {
                log.error("标签序列化失败", e);
                place.setTags("[]");
            }
        } else {
            place.setTags("[]");
        }
        
        // 设置默认值
        place.setScore(java.math.BigDecimal.ZERO);
        place.setReviewCount(0);
        place.setStatus(1);
        place.setCreateTime(LocalDateTime.now());
        place.setUpdateTime(LocalDateTime.now());
        
        // 处理布尔值转换为整数
        place.setHasRamp(placeDTO.getHasRamp() != null && placeDTO.getHasRamp() ? 1 : 0);
        place.setHasBraille(placeDTO.getHasBraille() != null && placeDTO.getHasBraille() ? 1 : 0);
        place.setHasElevator(placeDTO.getHasElevator() != null && placeDTO.getHasElevator() ? 1 : 0);
        place.setHasVoiceNavigation(placeDTO.getHasVoiceNavigation() != null && placeDTO.getHasVoiceNavigation() ? 1 : 0);
        place.setHasAccessibleRestroom(placeDTO.getHasAccessibleRestroom() != null && placeDTO.getHasAccessibleRestroom() ? 1 : 0);
        place.setHasSignLanguage(placeDTO.getHasSignLanguage() != null && placeDTO.getHasSignLanguage() ? 1 : 0);
        
        placeMapper.insert(place);
        log.info("创建地点成功: {}", place.getPlaceId());
    }

    @Override
    public IPage<PlaceVO> getPlaceList(Page<PlaceVO> page, String city, String keyword, Boolean hasRamp, Boolean hasBraille) {
        return placeMapper.selectPlacePage(page, city, keyword, hasRamp, hasBraille);
    }

    @Override
    public PlaceVO getPlaceById(Long placeId) {
        return placeMapper.selectPlaceById(placeId);
    }

    @Override
    public List<PlaceVO> getRecommendedPlaces(Integer limit) {
        return placeMapper.selectRecommendedPlaces(limit != null ? limit : 10);
    }

    @Override
    public List<PlaceVO> getNearbyPlaces(java.math.BigDecimal latitude, java.math.BigDecimal longitude, Double radius) {
        return placeMapper.selectNearbyPlaces(latitude, longitude, radius != null ? radius : 5.0);
    }
}
