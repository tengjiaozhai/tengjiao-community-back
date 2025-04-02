package com.tengjiao.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.tengjiao.community.mapper.BmsFollowMapper;
import com.tengjiao.community.mapper.TjMessageMapper;
import com.tengjiao.community.model.entity.BmsFollow;
import com.tengjiao.community.model.entity.TjMessage;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.service.BmsFollowService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;


@Service
public class BmsFollowServiceImpl extends ServiceImpl<BmsFollowMapper, BmsFollow> implements BmsFollowService {

    @Resource
    private TjMessageMapper messageMapper;

    @Override
    public void addMessage(String parentId, UmsUser umsUser) {
        TjMessage message = TjMessage.builder()
                .title(umsUser.getAlias()+"关注了你")
                .userId(parentId)
                .createTime(new Date())
                .build();
        messageMapper.insert(message);

    }
}
