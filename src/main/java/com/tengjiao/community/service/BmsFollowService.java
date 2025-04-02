package com.tengjiao.community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tengjiao.community.model.entity.BmsFollow;
import com.tengjiao.community.model.entity.UmsUser;


public interface BmsFollowService extends IService<BmsFollow> {

    /**
     * 添加信息
     * @param parentId 被关注人
     * @param umsUser 关注人
     */
    void addMessage(String parentId, UmsUser umsUser);
}
