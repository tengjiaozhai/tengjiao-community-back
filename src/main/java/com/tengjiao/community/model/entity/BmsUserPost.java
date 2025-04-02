package com.tengjiao.community.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @program: tengjiao-community-backend
 * @description: TODO
 * @author: smj
 * @create: 2022-02-18 11:59
 **/
@Data
@Builder
@TableName("bms_user_post")
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class BmsUserPost implements Serializable {
    private static final long serialVersionUID = -5028599844989220715L;

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("user_id")
    private String userId;

    @TableField("topic_id")
    private String topicId;

    /**
     * 是否收藏
     */
    @Builder.Default
    @TableField("is_collect")
    private Boolean isCollect = false;

    /**
     * 是否点赞
     */
    @Builder.Default
    @TableField("is_likes")
    private Boolean isLikes = false;

    @Builder.Default
    @TableField("likes_date")
    private String likesDate = null;
}
