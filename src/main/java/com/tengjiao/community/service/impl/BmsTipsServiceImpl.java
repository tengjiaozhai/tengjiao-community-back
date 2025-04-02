package com.tengjiao.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tengjiao.community.mapper.BmsTipsMapper;
import com.tengjiao.community.model.entity.BmsTips;
import com.tengjiao.community.service.BmsTipsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @program: tengjiao-community-backend
 * @description:
 * @author: smj
 * @create: 2021-11-27 16:48
 **/
@Service
@Slf4j
public class BmsTipsServiceImpl extends ServiceImpl<BmsTipsMapper,BmsTips> implements BmsTipsService {
    @Resource
    private BmsTipsMapper bmsTipsMapper;
    @Override
    public BmsTips getRandomTip() {
        BmsTips   todaysTip   = bmsTipsMapper.getRandomTip();
        return  todaysTip;
    }
}
