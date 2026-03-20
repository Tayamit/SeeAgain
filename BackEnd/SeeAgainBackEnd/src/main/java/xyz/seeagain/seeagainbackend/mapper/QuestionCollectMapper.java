package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import xyz.seeagain.seeagainbackend.pojo.entity.QuestionCollect;

/**
 * 问题收藏Mapper接口
 */
@Mapper
public interface QuestionCollectMapper extends BaseMapper<QuestionCollect> {

    /**
     * 检查用户是否已收藏问题
     */
    int existsByUserIdAndQuestionId(@Param("userId") Long userId, @Param("questionId") Long questionId);

    /**
     * 删除用户的收藏
     */
    int deleteByUserIdAndQuestionId(@Param("userId") Long userId, @Param("questionId") Long questionId);
}
