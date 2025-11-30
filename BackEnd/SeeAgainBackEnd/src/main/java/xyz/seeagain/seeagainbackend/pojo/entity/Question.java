package xyz.seeagain.seeagainbackend.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 问题实体类
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("question")
public class Question {

    /**
     * 问题ID，主键
     */
    @TableId(value = "question_id", type = IdType.AUTO)
    private Long questionId;

    /**
     * 问题标题
     */
    private String title;

    /**
     * 问题内容
     */
    private String content;

    /**
     * 作者ID
     */
    private Long authorId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 标签，JSON格式存储
     */
    private String tags;

    /**
     * 浏览量
     */
    private Integer views;

    /**
     * 点赞数
     */
    private Integer likes;

    /**
     * 回答数
     */
    private Integer answers;

    /**
     * 是否已解决：0未解决，1已解决
     */
    private Integer isSolved;

    /**
     * 采纳的回答ID
     */
    private Long acceptedAnswerId;

    /**
     * 状态：1正常，0删除
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
