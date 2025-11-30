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
 * 回答实体类
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("answer")
public class Answer {

    /**
     * 回答ID，主键
     */
    @TableId(value = "answer_id", type = IdType.AUTO)
    private Long answerId;

    /**
     * 问题ID
     */
    private Long questionId;

    /**
     * 作者ID
     */
    private Long authorId;

    /**
     * 回答内容
     */
    private String content;

    /**
     * 点赞数
     */
    private Integer likes;

    /**
     * 是否被采纳：0未采纳，1已采纳
     */
    private Integer isAccepted;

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
