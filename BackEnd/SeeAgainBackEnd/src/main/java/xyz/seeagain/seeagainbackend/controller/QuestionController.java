package xyz.seeagain.seeagainbackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.seeagain.seeagainbackend.Service.QuestionService;
import xyz.seeagain.seeagainbackend.pojo.dto.QuestionDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.QuestionVO;
import xyz.seeagain.seeagainbackend.common.result.Result;

/**
 * 问题Controller
 */
@RestController
@RequestMapping("/qa/question")
@Slf4j
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    /**
     * 创建问题
     */
    @PostMapping("/create")
    public Result createQuestion(@RequestBody QuestionDTO questionDTO) {
        log.info("创建问题: {}", questionDTO.getTitle());
        questionService.createQuestion(questionDTO);
        return Result.success();
    }

    /**
     * 获取问题列表
     */
    @GetMapping("/list")
    public Result<IPage<QuestionVO>> getQuestionList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "new") String sort,
            @RequestParam(required = false) String keyword) {
        
        Page<QuestionVO> pageParam = new Page<>(page, size);
        IPage<QuestionVO> result = questionService.getQuestionList(pageParam, categoryId, sort, keyword);
        return Result.success(result);
    }

    /**
     * 获取问题详情
     */
    @GetMapping("/detail")
    public Result<QuestionVO> getQuestionDetail(@RequestParam Long questionId) {
        log.info("获取问题详情: questionId={}", questionId);
        QuestionVO questionVO = questionService.getQuestionById(questionId);
        return Result.success(questionVO);
    }

    /**
     * 点赞问题
     */
    @PostMapping("/like")
    public Result likeQuestion(@RequestParam Long questionId, @RequestParam Long userId) {
        log.info("点赞问题: questionId={}, userId={}", questionId, userId);
        questionService.likeQuestion(questionId, userId);
        return Result.success();
    }

    /**
     * 收藏问题
     */
    @PostMapping("/collect")
    public Result collectQuestion(@RequestParam Long questionId, @RequestParam Long userId) {
        log.info("收藏问题: questionId={}, userId={}", questionId, userId);
        questionService.collectQuestion(questionId, userId);
        return Result.success();
    }

    /**
     * 取消收藏问题
     */
    @PostMapping("/uncollect")
    public Result uncollectQuestion(@RequestParam Long questionId, @RequestParam Long userId) {
        log.info("取消收藏问题: questionId={}, userId={}", questionId, userId);
        questionService.uncollectQuestion(questionId, userId);
        return Result.success();
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/isCollected")
    public Result<Boolean> isCollected(@RequestParam Long questionId, @RequestParam Long userId) {
        boolean collected = questionService.isCollected(questionId, userId);
        return Result.success(collected);
    }

    /**
     * 检查是否已点赞
     */
    @GetMapping("/isLiked")
    public Result<Boolean> isLiked(@RequestParam Long questionId, @RequestParam Long userId) {
        boolean liked = questionService.isLiked(questionId, userId);
        return Result.success(liked);
    }
}
