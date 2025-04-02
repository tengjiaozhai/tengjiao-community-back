package com.tengjiao.community.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * @program: tengjiao-community-backend
 * @description: 回复类
 * @author: smj
 * @create: 2022-02-21 15:30
 **/
@Data
@Builder
@TableName("bms_comment_reply")
@AllArgsConstructor
@NoArgsConstructor
public class BmsCommentReply implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;
    /**
     * 内容
     */
    @NotBlank(message = "内容不可以为空")
    @TableField(value = "content")
    private String content;

    @NotBlank(message = "内容不可以为空")
    @TableField(value = "be_content")
    private String beContent;

    /**
     * 作者ID
     */
    @TableField("user_id")
    private String userId;

    /**
     * topicID
     */
    @TableField("topic_id")
    private String topicId;

    /**
     * 被回复的人的评论id
     */
    @TableField("comment_id")
    private String commentId;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(value = "modify_time", fill = FieldFill.UPDATE)
    private Date modifyTime;
}
