package com.tengjiao.community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tengjiao.community.model.dto.ReplyDTO;
import com.tengjiao.community.model.entity.BmsCommentReply;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.model.vo.ReplyVO;

import java.util.List;

/**
 * @program: tengjiao-community-backend
 * @description: TODO
 * @author: smj
 * @create: 2022-02-21 15:35
 **/
public interface BmsCommentReplyService extends IService<BmsCommentReply> {
    List<ReplyVO> getReplies(String commentId);

    /**
     * 添加回复
     * @param dto
     * @param user
     * @return
     */
    BmsCommentReply create(ReplyDTO dto, UmsUser user);
}
