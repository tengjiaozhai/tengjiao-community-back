package com.tengjiao.community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tengjiao.community.model.entity.BmsTips;

/**
 * @program: tengjiao-community-backend
 * @description:
 * @author: smj
 * @create: 2021-11-27 16:48
 **/
public interface BmsTipsService extends IService<BmsTips> {
    BmsTips getRandomTip();
}
