package xyz.seeagain.seeagainbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import xyz.seeagain.seeagainbackend.pojo.entity.Question;
import xyz.seeagain.seeagainbackend.pojo.vo.QuestionVO;

import java.util.List;

/**
 * 问题Mapper接口
 */
@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 分页查询问题列表（带作者和分类信息）
     */
    IPage<QuestionVO> selectQuestionPage(Page<QuestionVO> page, 
                                         @Param("categoryId") Long categoryId,
                                         @Param("sort") String sort,
                                         @Param("keyword") String keyword);

    /**
     * 根据ID查询问题详情（带作者和分类信息）
     */
    QuestionVO selectQuestionById(@Param("questionId") Long questionId);

    /**
     * 增加问题浏览量
     */
    int increaseViews(@Param("questionId") Long questionId);

    /**
     * 更新问题点赞数
     */
    int updateLikes(@Param("questionId") Long questionId, @Param("increment") Integer increment);

    /**
     * 更新回答数量
     */
    int updateAnswerCount(@Param("questionId") Long questionId, @Param("increment") Integer increment);

    /**
     * 设置采纳答案
     */
    int setAcceptedAnswer(@Param("questionId") Long questionId, @Param("answerId") Long answerId);

    /**
     * 获取热门问题
     */
    List<QuestionVO> selectHotQuestions(@Param("limit") Integer limit);
}
