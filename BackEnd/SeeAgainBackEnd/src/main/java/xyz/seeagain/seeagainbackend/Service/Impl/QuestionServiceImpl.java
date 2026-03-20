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
import xyz.seeagain.seeagainbackend.mapper.QuestionCollectMapper;
import xyz.seeagain.seeagainbackend.mapper.QuestionLikeMapper;
import xyz.seeagain.seeagainbackend.mapper.QuestionMapper;
import xyz.seeagain.seeagainbackend.pojo.dto.QuestionDTO;
import xyz.seeagain.seeagainbackend.pojo.entity.Question;
import xyz.seeagain.seeagainbackend.pojo.entity.QuestionCollect;
import xyz.seeagain.seeagainbackend.pojo.entity.QuestionLike;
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
    private QuestionCollectMapper questionCollectMapper;

    @Autowired
    private QuestionLikeMapper questionLikeMapper;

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
        // 检查是否已点赞
        if (questionLikeMapper.existsByUserIdAndQuestionId(userId, questionId) > 0) {
            log.info("用户{}已点赞问题{}", userId, questionId);
            return;
        }

        // 添加点赞记录
        QuestionLike like = QuestionLike.builder()
                .userId(userId)
                .questionId(questionId)
                .createTime(LocalDateTime.now())
                .build();
        questionLikeMapper.insert(like);

        // 增加点赞数
        questionMapper.updateLikes(questionId, 1);
        log.info("用户{}点赞问题{}", userId, questionId);
    }

    @Override
    public void unlikeQuestion(Long questionId, Long userId) {
        // 检查是否已点赞
        if (questionLikeMapper.existsByUserIdAndQuestionId(userId, questionId) == 0) {
            log.info("用户{}未点赞问题{}", userId, questionId);
            return;
        }

        // 删除点赞记录
        questionLikeMapper.deleteByUserIdAndQuestionId(userId, questionId);

        // 减少点赞数
        questionMapper.updateLikes(questionId, -1);
        log.info("用户{}取消点赞问题{}", userId, questionId);
    }

    @Override
    public void collectQuestion(Long questionId, Long userId) {
        // 检查是否已收藏
        if (questionCollectMapper.existsByUserIdAndQuestionId(userId, questionId) > 0) {
            log.info("用户{}已收藏问题{}", userId, questionId);
            return;
        }

        QuestionCollect collect = QuestionCollect.builder()
                .userId(userId)
                .questionId(questionId)
                .createTime(LocalDateTime.now())
                .build();

        questionCollectMapper.insert(collect);
        log.info("用户{}收藏问题{}", userId, questionId);
    }

    @Override
    public void uncollectQuestion(Long questionId, Long userId) {
        questionCollectMapper.deleteByUserIdAndQuestionId(userId, questionId);
        log.info("用户{}取消收藏问题{}", userId, questionId);
    }

    @Override
    public boolean isCollected(Long questionId, Long userId) {
        return questionCollectMapper.existsByUserIdAndQuestionId(userId, questionId) > 0;
    }

    @Override
    public boolean isLiked(Long questionId, Long userId) {
        return questionLikeMapper.existsByUserIdAndQuestionId(userId, questionId) > 0;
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
