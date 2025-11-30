package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import xyz.seeagain.seeagainbackend.pojo.entity.Answer;
import xyz.seeagain.seeagainbackend.pojo.vo.AnswerVO;

import java.util.List;

/**
 * 回答Mapper接口
 */
@Mapper
public interface AnswerMapper extends BaseMapper<Answer> {

    /**
     * 根据问题ID查询回答列表（带作者信息）
     */
    List<AnswerVO> selectAnswersByQuestionId(@Param("questionId") Long questionId);

    /**
     * 根据ID查询回答详情（带作者信息）
     */
    AnswerVO selectAnswerById(@Param("answerId") Long answerId);

    /**
     * 更新回答点赞数
     */
    int updateLikes(@Param("answerId") Long answerId, @Param("increment") Integer increment);

    /**
     * 设置采纳状态
     */
    int setAccepted(@Param("answerId") Long answerId, @Param("accepted") Integer accepted);

    /**
     * 取消问题的采纳答案
     */
    int cancelQuestionAcceptedAnswer(@Param("questionId") Long questionId);
}
