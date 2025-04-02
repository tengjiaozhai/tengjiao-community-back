package com.tengjiao.community.model.vo;

import lombok.Data;

/**
 * @program: tengjiao-community-backend
 * @description: 点赞和收藏接收参数类
 * @author: smj
 * @create: 2022-02-18 11:54
 **/
@Data
public class CollectVO {

    /**
     * 用户id
      */
    private String userId;
    /**
     * 帖子id
     */
    private String postId;
}
