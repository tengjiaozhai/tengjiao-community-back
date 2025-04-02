package com.tengjiao.community.model.vo;

import lombok.Data;

import java.util.Date;


@Data
public class ReplyVO {

    private String id;

    private String content;

    private String beContent;

    private String topicId;

    private String userId;

    private String commentId;

    private String username;

    private String alias;

    private String avatar;

    private Date createTime;

}
