package xyz.seeagain.seeagainbackend.Service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import xyz.seeagain.seeagainbackend.Service.QuestionService;
import xyz.seeagain.seeagainbackend.mapper.QuestionMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.QuestionDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Question;
import xyz.seeagain.seeagainbackend.pojo.vo.QuestionVO;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 问题Service实现类
 */
@Service
@Slf4j
public class QuestionServiceImpl implements QuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void createQuestion(QuestionDTO questionDTO) {
        Question question = new Question();
        BeanUtils.copyProperties(questionDTO, question);
        
        // 处理标签
        if (questionDTO.getTags() != null && !questionDTO.getTags().isEmpty()) {
            try {
                question.setTags(objectMapper.writeValueAsString(questionDTO.getTags()));
            } catch (JsonProcessingException e) {
                log.error("标签序列化失败", e);
                question.setTags("[]");
            }
        } else {
            question.setTags("[]");
        }
        
        // 设置默认值
        question.setViews(0);
        question.setLikes(0);
        question.setAnswers(0);
        question.setIsSolved(0);
        question.setStatus(1);
        question.setCreateTime(LocalDateTime.now());
        question.setUpdateTime(LocalDateTime.now());
        
        questionMapper.insert(question);
        log.info("创建问题成功: {}", question.getQuestionId());
    }

    @Override
    public IPage<QuestionVO> getQuestionList(Page<QuestionVO> page, Long categoryId, String sort, String keyword) {
        IPage<QuestionVO> result = questionMapper.selectQuestionPage(page, categoryId, sort, keyword);
        
        // 格式化时间
        result.getRecords().forEach(this::formatTime);
        
        return result;
    }

    @Override
    public QuestionVO getQuestionById(Long questionId) {
        // 增加浏览量
        questionMapper.increaseViews(questionId);
        
        QuestionVO questionVO = questionMapper.selectQuestionById(questionId);
        if (questionVO != null) {
            formatTime(questionVO);
        }
        
        return questionVO;
    }

    @Override
    public void likeQuestion(Long questionId, Long userId) {
        // 这里可以添加点赞记录逻辑
        questionMapper.updateLikes(questionId, 1);
        log.info("用户{}点赞问题{}", userId, questionId);
    }

    @Override
    public void unlikeQuestion(Long questionId, Long userId) {
        // 这里可以添加取消点赞记录逻辑
        questionMapper.updateLikes(questionId, -1);
        log.info("用户{}取消点赞问题{}", userId, questionId);
    }

    /**
     * 格式化时间
     */
    private void formatTime(QuestionVO questionVO) {
        if (questionVO.getCreateTime() != null) {
            questionVO.setCreateTimeStr(questionVO.getCreateTime().format(DATE_TIME_FORMATTER));
        }
    }
}
