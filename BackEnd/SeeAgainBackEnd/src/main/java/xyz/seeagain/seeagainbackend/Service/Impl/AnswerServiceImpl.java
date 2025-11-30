package xyz.seeagain.seeagainbackend.Service.Impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import xyz.seeagain.seeagainbackend.Service.AnswerService;
import xyz.seeagain.seeagainbackend.mapper.AnswerMapper;
import xyz.seeagain.seeagainbackend.mapper.QuestionMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.AnswerDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Answer;
import xyz.seeagain.seeagainbackend.pojo.vo.AnswerVO;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 回答Service实现类
 */
@Service
@Slf4j
public class AnswerServiceImpl implements AnswerService {

    @Autowired
    private AnswerMapper answerMapper;

    @Autowired
    private QuestionMapper questionMapper;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void createAnswer(AnswerDTO answerDTO) {
        Answer answer = new Answer();
        BeanUtils.copyProperties(answerDTO, answer);
        
        // 设置默认值
        answer.setLikes(0);
        answer.setIsAccepted(0);
        answer.setStatus(1);
        answer.setCreateTime(LocalDateTime.now());
        answer.setUpdateTime(LocalDateTime.now());
        
        answerMapper.insert(answer);
        
        // 更新问题的回答数量
        questionMapper.updateAnswerCount(answerDTO.getQuestionId(), 1);
        
        log.info("创建回答成功: {}", answer.getAnswerId());
    }

    @Override
    public List<AnswerVO> getAnswersByQuestionId(Long questionId) {
        List<AnswerVO> answers = answerMapper.selectAnswersByQuestionId(questionId);
        
        // 格式化时间
        answers.forEach(this::formatTime);
        
        return answers;
    }

    @Override
    public void likeAnswer(Long answerId, Long userId) {
        answerMapper.updateLikes(answerId, 1);
        log.info("用户{}点赞回答{}", userId, answerId);
    }

    @Override
    public void unlikeAnswer(Long answerId, Long userId) {
        answerMapper.updateLikes(answerId, -1);
        log.info("用户{}取消点赞回答{}", userId, answerId);
    }

    @Override
    public void acceptAnswer(Long answerId, Long questionAuthorId) {
        // 获取回答信息
        AnswerVO answer = answerMapper.selectAnswerById(answerId);
        if (answer == null) {
            throw new RuntimeException("回答不存在");
        }
        
        // 取消该问题的其他采纳答案
        answerMapper.cancelQuestionAcceptedAnswer(answer.getQuestionId());
        
        // 设置当前回答为采纳状态
        answerMapper.setAccepted(answerId, 1);
        
        // 更新问题的采纳答案ID和解决状态
        questionMapper.setAcceptedAnswer(answer.getQuestionId(), answerId);
        
        log.info("问题作者{}采纳回答{}", questionAuthorId, answerId);
    }

    /**
     * 格式化时间
     */
    private void formatTime(AnswerVO answerVO) {
        if (answerVO.getCreateTime() != null) {
            answerVO.setCreateTimeStr(answerVO.getCreateTime().format(DATE_TIME_FORMATTER));
        }
    }
}
