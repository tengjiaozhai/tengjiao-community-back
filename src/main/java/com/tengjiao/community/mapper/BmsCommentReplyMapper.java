package com.tengjiao.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tengjiao.community.model.entity.BmsCommentReply;
import com.tengjiao.community.model.vo.ReplyVO;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @program: tengjiao-community-backend
 * @description: TODO
 * @author: smj
 * @create: 2022-02-21 15:34
 **/
@Repository
public interface BmsCommentReplyMapper extends BaseMapper<BmsCommentReply> {
    List<ReplyVO> getRelies(String commentId);

}
