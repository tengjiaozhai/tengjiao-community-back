package com.tengjiao.community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tengjiao.community.mapper.BmsCommentMapper;
import com.tengjiao.community.mapper.BmsCommentReplyMapper;
import com.tengjiao.community.mapper.BmsTopicMapper;
import com.tengjiao.community.mapper.TjMessageMapper;
import com.tengjiao.community.model.dto.ReplyDTO;
import com.tengjiao.community.model.entity.*;
import com.tengjiao.community.model.vo.ReplyVO;
import com.tengjiao.community.service.BmsCommentReplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @program: tengjiao-community-backend
 * @description: TODO
 * @author: smj
 * @create: 2022-02-21 15:35
 **/
@Service
public class BmsCommentReplyServiceImpl extends
        ServiceImpl<BmsCommentReplyMapper, BmsCommentReply> implements BmsCommentReplyService {

    @Autowired
    private BmsCommentMapper commentMapper;
    @Autowired
    private BmsTopicMapper topicMapper;
    @Autowired
    private TjMessageMapper messageMapper;

    @Override
    public List<ReplyVO> getReplies(String commentId) {

        return this.baseMapper.getRelies(commentId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public BmsCommentReply create(ReplyDTO dto, UmsUser user) {
        BmsComment bmsComment = commentMapper.selectById(dto.getCommentId());
        BmsCommentReply commentReply = BmsCommentReply.builder()
                 .userId(user.getId())
                 .content(dto.getContent())
                 .beContent(bmsComment.getContent())
                 .commentId(dto.getCommentId())
                 .topicId(dto.getTopicId())
                 .createTime(new Date())
                 .build();
         this.baseMapper.insert(commentReply);

         // 被回复的人生成消息
        BmsPost topic = topicMapper.selectById(dto.getTopicId());
        TjMessage message = TjMessage.builder()
                .title(topic.getTitle()+" "+user.getAlias()+"回复了你")
                .content(dto.getContent())
                .userId(bmsComment.getUserId())
                .createTime(new Date())
                .build();
        messageMapper.insert(message);
         return commentReply;
    }
}
