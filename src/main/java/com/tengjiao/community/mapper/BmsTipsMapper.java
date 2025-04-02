package com.tengjiao.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tengjiao.community.model.entity.BmsTips;
import org.apache.ibatis.annotations.Mapper;

/**
 * @program: tengjiao-community-backend
 * @description:
 * @author: smj
 * @create: 2021-11-27 16:37
 **/
@Mapper
public interface BmsTipsMapper extends BaseMapper<BmsTips> {
    BmsTips getRandomTip();
}
