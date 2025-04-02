package com.tengjiao.community.model.dto;

import lombok.Data;

import java.io.Serializable;


@Data
public class ReplyDTO implements Serializable {
    private static final long serialVersionUID = -5957433707110390852L;

    private String userName;

    private String commentId;

    private String topicId;

    /**
     * 内容
     */
    private String content;



}
