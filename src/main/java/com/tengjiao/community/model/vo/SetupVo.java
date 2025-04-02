package com.tengjiao.community.model.vo;

import lombok.Data;

/**
 * @program: tengjiao-community-backend
 * @description: 置顶和加精接收参数类
 * @author: smj
 * @create: 2022-02-16 12:17
 **/
@Data
public class SetupVo {

    /**
     * 角色id
     */
    private Integer roleId;
    /**
     * 帖子id
     */
    private String id;
}
