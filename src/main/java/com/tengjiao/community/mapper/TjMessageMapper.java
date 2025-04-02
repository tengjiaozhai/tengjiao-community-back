package com.tengjiao.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tengjiao.community.model.entity.TjMessage;
import org.springframework.stereotype.Repository;

/**
 * 个人消息持久层
 *
 * @author 沈鸣杰
 * @since 2024-05-27 17:07
 */

@Repository
public interface TjMessageMapper extends BaseMapper<TjMessage> {
}
