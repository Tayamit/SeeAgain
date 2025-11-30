package xyz.seeagain.seeagainbackend.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import xyz.seeagain.seeagainbackend.Service.AnswerService;
import xyz.seeagain.seeagainbackend.pojo.dto.AnswerDTO;
import xyz.seeagain.seeagainbackend.pojo.vo.AnswerVO;
import xyz.seeagain.seeagainbackend.common.result.Result;

import java.util.List;

/**
 * 回答Controller
 */
@RestController
@RequestMapping("/qa/answer")
@Slf4j
public class AnswerController {

    @Autowired
    private AnswerService answerService;

    /**
     * 创建回答
     */
    @PostMapping("/create")
    public Result createAnswer(@RequestBody AnswerDTO answerDTO) {
        log.info("创建回答: questionId={}", answerDTO.getQuestionId());
        answerService.createAnswer(answerDTO);
        return Result.success();
    }

    /**
     * 获取回答列表
     */
    @GetMapping("/list")
    public Result<List<AnswerVO>> getAnswerList(@RequestParam Long questionId) {
        log.info("获取回答列表: questionId={}", questionId);
        List<AnswerVO> answers = answerService.getAnswersByQuestionId(questionId);
        return Result.success(answers);
    }

    /**
     * 点赞回答
     */
    @PostMapping("/like")
    public Result likeAnswer(@RequestParam Long answerId, @RequestParam Long userId) {
        log.info("点赞回答: answerId={}, userId={}", answerId, userId);
        answerService.likeAnswer(answerId, userId);
        return Result.success();
    }

    /**
     * 采纳回答
     */
    @PostMapping("/accept")
    public Result acceptAnswer(@RequestParam Long answerId, @RequestParam Long questionAuthorId) {
        log.info("采纳回答: answerId={}, questionAuthorId={}", answerId, questionAuthorId);
        answerService.acceptAnswer(answerId, questionAuthorId);
        return Result.success();
    }
}
