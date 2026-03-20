package xyz.seeagain.seeagainbackend.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import xyz.seeagain.seeagainbackend.pojo.dto.QuestionDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.QuestionVO;

import java.util.List;

/**
 * 问题Service接口
 */
public interface QuestionService {

    /**
     * 创建问题
     */
    void createQuestion(QuestionDTO questionDTO);

    /**
     * 分页查询问题列表
     */
    IPage<QuestionVO> getQuestionList(Page<QuestionVO> page, Long categoryId, String sort, String keyword);

    /**
     * 根据ID获取问题详情
     */
    QuestionVO getQuestionById(Long questionId);

    /**
     * 点赞问题
     */
    void likeQuestion(Long questionId, Long userId);

    /**
     * 取消点赞问题
     */
    void unlikeQuestion(Long questionId, Long userId);

    /**
     * 收藏问题
     */
    void collectQuestion(Long questionId, Long userId);

    /**
     * 取消收藏问题
     */
    void uncollectQuestion(Long questionId, Long userId);

    /**
     * 检查用户是否已收藏问题
     */
    boolean isCollected(Long questionId, Long userId);

    /**
     * 检查用户是否已点赞问题
     */
    boolean isLiked(Long questionId, Long userId);
}
