package com.tengjiao.community.controller;


import com.tengjiao.community.common.api.ApiResult;
import com.tengjiao.community.model.dto.CommentDTO;
import com.tengjiao.community.model.dto.ReplyDTO;
import com.tengjiao.community.model.entity.BmsComment;
import com.tengjiao.community.model.entity.BmsCommentReply;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.model.vo.CommentVO;
import com.tengjiao.community.model.vo.ReplyVO;
import com.tengjiao.community.service.BmsCommentReplyService;
import com.tengjiao.community.service.BmsCommentService;
import com.tengjiao.community.service.UmsUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

import static com.tengjiao.community.jwt.JwtUtil.USER_NAME;


@RestController
@RequestMapping("/comment")
public class BmsCommentController extends BaseController {

    @Resource
    private BmsCommentService bmsCommentService;
    @Resource
    private UmsUserService umsUserService;
    @Resource
    private BmsCommentReplyService commentReplyService;

    @GetMapping("/get_comments")
    public ApiResult<List<CommentVO>> getCommentsByTopicID(@RequestParam(value = "topicid", defaultValue = "1") String topicid) {
        List<CommentVO> lstBmsComment = bmsCommentService.getCommentsByTopicID(topicid);
        return ApiResult.success(lstBmsComment);
    }
    @PostMapping("/add_comment")
    public ApiResult<BmsComment> add_comment(@RequestHeader(value = USER_NAME) String userName,
                                             @RequestBody CommentDTO dto) {
        UmsUser user = umsUserService.getUserByUsername(userName);
        BmsComment comment = bmsCommentService.create(dto, user);
        return ApiResult.success(comment);
    }

    /**
     *  查看评论下的回复
     * @param commentId
     * @return
     */
    @GetMapping("/get_replies")
    public ApiResult<List<ReplyVO>> getRepliesByTopicID(@RequestParam String commentId) {
        List<ReplyVO> replies = commentReplyService.getReplies(commentId);
        return ApiResult.success(replies);
    }

    /**
     * 添加回复
     * @param dto
     * @return
     */
    @PostMapping("/add_reply")
    public ApiResult<BmsCommentReply> add_reply(@RequestBody ReplyDTO dto) {
        UmsUser user = umsUserService.getUserByUsername(dto.getUserName());
        BmsCommentReply reply = commentReplyService.create(dto, user);
        return ApiResult.success(reply);
    }

    /**
     * 删除评论
     * @return
     */
    @DeleteMapping("/delete_comment")
    public ApiResult del_comment( String commentId) {
        if(bmsCommentService.removeById(commentId)){
            return ApiResult.success(null,"删除成功");
        }
        return ApiResult.failed("删除失败");
    }

    /**
     * 删除回复
     * @return
     */
    @DeleteMapping("/delete_reply")
    public ApiResult del_reply( String replyId) {
         if(commentReplyService.removeById(replyId)){
             return ApiResult.success(null,"删除成功");
         }
         return ApiResult.failed("删除失败");
    }
}
