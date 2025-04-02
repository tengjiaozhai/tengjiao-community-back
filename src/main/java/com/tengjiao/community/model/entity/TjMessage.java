package com.tengjiao.community.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 个人消息实体
 *
 * @author 沈鸣杰
 * @since 2024-05-27 16:59
 */

@Data
@TableName("tj_message")
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class TjMessage implements Serializable {
    private static final long serialVersionUID = -5051120337175047163L;

    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    @TableField("title")
    private String title;

    @TableField("content")
    private String content;

    @TableField(value = "user_id")
    private String userId;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;
}
