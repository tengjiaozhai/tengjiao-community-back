package com.tengjiao.community.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.tengjiao.community.mapper.BmsCommentMapper;
import com.tengjiao.community.mapper.BmsTopicMapper;
import com.tengjiao.community.mapper.TjMessageMapper;
import com.tengjiao.community.model.dto.CommentDTO;
import com.tengjiao.community.model.entity.BmsComment;
import com.tengjiao.community.model.entity.BmsPost;
import com.tengjiao.community.model.entity.TjMessage;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.model.vo.CommentVO;
import com.tengjiao.community.service.BmsCommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Slf4j
@Service
public class BmsCommentServiceImpl extends ServiceImpl<BmsCommentMapper, BmsComment> implements BmsCommentService {

    @Autowired
    private TjMessageMapper messageMapper;
    @Autowired
    private BmsTopicMapper topicMapper;

    @Override
    public List<CommentVO> getCommentsByTopicID(String topicid) {
        List<CommentVO> lstBmsComment = new ArrayList<CommentVO>();
        try {
            lstBmsComment = this.baseMapper.getCommentsByTopicID(topicid);
        } catch (Exception e) {
            log.info("lstBmsComment失败");
        }
        return lstBmsComment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BmsComment create(CommentDTO dto, UmsUser user) {
        String content = dto.getContent();
        // 截取真正的内容
//        content = content.substring(content.lastIndexOf(":")+1);
        BmsComment comment = BmsComment.builder()
                .userId(user.getId())
                .content(content)
                .topicId(dto.getTopic_id())
                .createTime(new Date())
                .build();
        this.baseMapper.insert(comment);

        BmsPost bmsPost = topicMapper.selectById(dto.getTopic_id());

        if (CollectionUtils.isNotEmpty(dto.getIdList())){
            // 被艾特的人生成消息
            for (String id : dto.getIdList()) {
                TjMessage message = TjMessage.builder()
                        .title(bmsPost.getTitle()+" "+user.getAlias()+"@了你")
                        .content(content)
                        .userId(id)
                        .createTime(new Date())
                        .build();
                messageMapper.insert(message);
            }
        }

        // 被评论的作者生成消息
        TjMessage message = TjMessage.builder()
                .title(bmsPost.getTitle()+" "+user.getAlias()+"评论了你")
                .content(content)
                .userId(bmsPost.getUserId())
                .createTime(new Date())
                .build();
        messageMapper.insert(message);
        return comment;
    }
}
