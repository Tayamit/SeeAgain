package xyz.seeagain.seeagainbackend.Service;

import xyz.seeagain.seeagainbackend.pojo.dto.AnswerDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.AnswerVO;

import java.util.List;

/**
 * 回答Service接口
 */
public interface AnswerService {

    /**
     * 创建回答
     */
    void createAnswer(AnswerDTO answerDTO);

    /**
     * 根据问题ID获取回答列表
     */
    List<AnswerVO> getAnswersByQuestionId(Long questionId);

    /**
     * 点赞回答
     */
    void likeAnswer(Long answerId, Long userId);

    /**
     * 取消点赞回答
     */
    void unlikeAnswer(Long answerId, Long userId);

    /**
     * 采纳回答
     */
    void acceptAnswer(Long answerId, Long questionAuthorId);
}
