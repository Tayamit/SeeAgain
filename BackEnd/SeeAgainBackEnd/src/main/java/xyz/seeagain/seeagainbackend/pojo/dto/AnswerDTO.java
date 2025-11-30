package xyz.seeagain.seeagainbackend.pojo.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 回答DTO
 */
@Data
public class AnswerDTO {

    /**
     * 回答ID
     */
    private Long answerId;

    /**
     * 问题ID
     */
    @NotNull(message = "问题ID不能为空")
    private Long questionId;

    /**
     * 作者ID
     */
    @NotNull(message = "作者ID不能为空")
    private Long authorId;

    /**
     * 回答内容
     */
    @NotBlank(message = "回答内容不能为空")
    @Size(min = 10, message = "回答内容至少10个字符")
    private String content;
}
