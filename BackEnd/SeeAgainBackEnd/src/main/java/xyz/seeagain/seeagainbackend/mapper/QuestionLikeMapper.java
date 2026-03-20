package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import xyz.seeagain.seeagainbackend.pojo.entity.QuestionLike;

/**
 * 问题点赞Mapper接口
 */
@Mapper
public interface QuestionLikeMapper extends BaseMapper<QuestionLike> {

    /**
     * 检查用户是否已点赞问题
     */
    int existsByUserIdAndQuestionId(@Param("userId") Long userId, @Param("questionId") Long questionId);

    /**
     * 删除用户的点赞记录
     */
    int deleteByUserIdAndQuestionId(@Param("userId") Long userId, @Param("questionId") Long questionId);
}
