package com.tengjiao.community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tengjiao.community.model.dto.CommentDTO;
import com.tengjiao.community.model.entity.BmsComment;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.model.vo.CommentVO;


import java.util.List;


public interface BmsCommentService extends IService<BmsComment> {
    /**
     *
     *
     * @param topicid
     * @return {@link BmsComment}
     */
    List<CommentVO> getCommentsByTopicID(String topicid);

    
    BmsComment create(CommentDTO dto, UmsUser principal);
}
