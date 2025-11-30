package xyz.seeagain.seeagainbackend.pojo.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 问题DTO
 */
@Data
public class QuestionDTO {

    /**
     * 问题ID
     */
    private Long questionId;

    /**
     * 问题标题
     */
    @NotBlank(message = "问题标题不能为空")
    @Size(min = 5, max = 200, message = "问题标题长度必须在5-200字符之间")
    private String title;

    /**
     * 问题内容
     */
    @NotBlank(message = "问题内容不能为空")
    @Size(min = 10, message = "问题内容至少10个字符")
    private String content;

    /**
     * 作者ID
     */
    @NotNull(message = "作者ID不能为空")
    private Long authorId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 标签列表
     */
    private List<String> tags;
}
