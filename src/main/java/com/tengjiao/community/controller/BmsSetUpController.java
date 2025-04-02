package com.tengjiao.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tengjiao.community.common.api.ApiResult;
import com.tengjiao.community.model.entity.BmsPost;
import com.tengjiao.community.model.entity.BmsUserPost;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.model.vo.PostVO;
import com.tengjiao.community.model.vo.SetupVo;
import com.tengjiao.community.service.BmsPostService;
import com.tengjiao.community.service.BmsUserPostService;
import com.tengjiao.community.service.UmsUserService;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * @program: tengjiao-community-backend
 * @description: TODO
 * @author: smj
 * @create: 2022-02-16 09:39
 **/
@RestController
@RequestMapping("/setup")
@CrossOrigin
public class BmsSetUpController {

    @Autowired
    private BmsPostService bmsPostService;


    @Autowired
    private BmsUserPostService userPostService;

    /**
     * 设置加精
     * @param
     * @return
     */
    @PostMapping("/refined")
    public ApiResult<BmsPost> refinedPost(SetupVo setupVo) {
        if (setupVo.getRoleId() == 1 ){
            BmsPost bmsPost = bmsPostService.selectById(setupVo.getId());
            bmsPost.setEssence(true);
            bmsPostService.updateById(bmsPost);
            return ApiResult.success(bmsPost,"设置成功");
        }
        return ApiResult.failed("你无权设置");
    }

    /**
     * 取消加精
     * @param setupVo
     * @return
     */
    @PostMapping("/cancel/refined")
    public ApiResult<BmsPost> cancelRefinedPost(SetupVo setupVo) {
        if (setupVo.getRoleId() == 1 ){
            BmsPost bmsPost = bmsPostService.selectById(setupVo.getId());
            bmsPost.setEssence(false);
            bmsPostService.updateById(bmsPost);
            return ApiResult.success(bmsPost,"取消加精成功");
        }
        return ApiResult.failed("你无权设置");
    }

    /**
     * 获取精华帖
     * @return
     */
    @GetMapping("/get/refined")
    public ApiResult<Page<PostVO>> getRefinedPost(@RequestParam("pageNum") Integer pageNum,
                                                   @RequestParam("pageSize") Integer pageSize) {
        // 判断是否管理员
        Page<PostVO> results = bmsPostService.getRefined( new Page<>(pageNum, pageSize));
        return ApiResult.success(results);
    }


    /**
     * 获取置顶帖
     * @return
     */
    @GetMapping("/get/top")
    public ApiResult<List<BmsPost>> getTopPost() {
        // 判断是否管理员
        List<BmsPost> list = bmsPostService.list(new LambdaQueryWrapper<BmsPost>()
                .eq(BmsPost::getTop, true));
        return ApiResult.success(list);
    }

    /**
     * 收藏
     * @param
     * @return
     */
    @PutMapping("/collect")
    public ApiResult<BmsUserPost> collectPost(@RequestBody BmsUserPost bmsUserPost) {
        BmsUserPost one = userPostService.getOne(new LambdaQueryWrapper<BmsUserPost>()
                .eq(BmsUserPost::getTopicId, bmsUserPost.getTopicId())
                .eq(BmsUserPost::getUserId, bmsUserPost.getUserId()));
        // 添加收藏信息
        BmsPost topic = bmsPostService.getById(bmsUserPost.getTopicId());
        bmsPostService.addMessage(topic,bmsUserPost.getUserId(),"收藏");
        if (!ObjectUtils.isEmpty(one)){
            one.setIsCollect(true);
            if (userPostService.updateById(one)) {
                return ApiResult.success(one, "收藏成功");
            }
        }
        else {
            bmsUserPost.setIsCollect(true);
            if (userPostService.save(bmsUserPost)) {
                return ApiResult.success(one, "收藏成功");
            }
        }
        return ApiResult.failed("收藏失败");
    }

    /**
     * 已发表文章
     * @param
     * @return
     */
    @PostMapping("/published")
    public ApiResult<List<PostVO>> publishedPost(@RequestBody BmsUserPost bmsUserPost) {
        List<PostVO> page = bmsPostService.getPublished(bmsUserPost.getUserId());
        return ApiResult.success(page);
    }

    /**
     * 取消收藏
     * @param
     * @return
     */
    @PutMapping("/cancel/collect")
    public ApiResult<BmsUserPost> cancelCollectPost(@RequestBody BmsUserPost bmsUserPost) {
        BmsUserPost one = userPostService.getOne(new LambdaQueryWrapper<BmsUserPost>()
                .eq(BmsUserPost::getTopicId, bmsUserPost.getTopicId())
                .eq(BmsUserPost::getUserId, bmsUserPost.getUserId()));
        if (userPostService.removeById(one.getId())){
            return ApiResult.success(bmsUserPost,"取消收藏成功");
        }
        return ApiResult.failed("取消收藏失败");
    }


    /**
     * 是否收藏
     * @param
     * @return
     */
    @GetMapping("/is/collect")
    public ApiResult<Object> isCollectPost(@RequestParam("userId") String userId,@RequestParam("topicId") String topicId) {
        BmsUserPost one = userPostService.getOne(new LambdaQueryWrapper<BmsUserPost>()
                .eq(BmsUserPost::getTopicId, topicId)
                .eq(BmsUserPost::getUserId, userId));
        if (one == null){
            return ApiResult.success(false);
        }
        if (!ObjectUtils.isEmpty(one)){
            return ApiResult.success(one.getIsCollect());
        }
        return ApiResult.success(one.getIsCollect());
    }


    /**
     * 查看收藏夹
     * @return
     */
    @GetMapping("/get/collect")
    public ApiResult<Page<PostVO>> getCollectPost(@RequestParam("userId") String userId,
                                                  @RequestParam("pageNum") Integer pageNum,
                                                  @RequestParam("pageSize") Integer pageSize) {
        // 判断是否管理员
        Page<PostVO> results = bmsPostService.getCollects(userId, new Page<>(pageNum, pageSize));
        return ApiResult.success(results);
    }

    /**
     * 收藏数
     */
    @GetMapping("/get/collect/numbers")
    public ApiResult<Integer> getCollectNumbers(String topicId){
        return ApiResult.success(userPostService.list(
                new LambdaQueryWrapper<BmsUserPost>().eq(BmsUserPost::getTopicId,topicId)
        ).size());
    }

    /**
     * 点赞
     */
    @PutMapping("/like")
    @Transactional(rollbackFor = Exception.class)
    public ApiResult<BmsPost> likePosts(String topicId,String userId){
        // 查询记录
        BmsUserPost one = userPostService.getOne(new LambdaQueryWrapper<BmsUserPost>()
                .eq(BmsUserPost::getTopicId, topicId)
                .eq(BmsUserPost::getUserId, userId));
        BmsPost bmsPost = bmsPostService.selectById(topicId);
        bmsPost.setLikes(bmsPost.getLikes()+1);
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        String dateName = df.format(calendar.getTime());

        bmsPostService.addMessage(bmsPost,userId,"点赞");
        // 不为空更新  为空插入（插入新的）
        if (!ObjectUtils.isEmpty(one)){
            one.setIsLikes(true);
            // 日期到天
            one.setLikesDate(dateName);
            if (bmsPostService.updateById(bmsPost)&&userPostService.updateById(one)) {
                return ApiResult.success(bmsPost, "点赞成功");
            }
        }
        else {
            BmsUserPost bmsUserPost = new BmsUserPost();
            bmsUserPost.setUserId(userId);
            bmsUserPost.setTopicId(topicId);
            bmsUserPost.setIsLikes(true);
            bmsUserPost.setLikesDate(dateName);
            if (bmsPostService.updateById(bmsPost)&&userPostService.save(bmsUserPost)) {
                return ApiResult.success(bmsPost, "点赞成功");
            }
        }
        return ApiResult.failed("点赞失败");
    }

    /**
     * 取消点赞
     */
    @PutMapping("/cancel/like")
    public ApiResult<BmsPost> cancelLikePosts(String topicId,String userId){
        // 查询记录
        BmsPost bmsPost = bmsPostService.selectById(topicId);
        bmsPost.setLikes(bmsPost.getLikes()-1);
        // 不为空更新  为空插入（插入新的）
        if (bmsPostService.updateById(bmsPost)) {
            return ApiResult.success(bmsPost, "取消成功");
        }
        return ApiResult.failed("取消失败");
    }

    /**
     * 校验点赞是否隔天
     */
    @GetMapping("/is/like")
    public ApiResult<Boolean> isFollow(String topicId,String userId) {
        BmsUserPost one = userPostService.getOne(new LambdaQueryWrapper<BmsUserPost>()
                .eq(BmsUserPost::getTopicId, topicId)
                .eq(BmsUserPost::getUserId, userId));
        if (one == null){
            return ApiResult.success(false);
        }
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        String dateName = df.format(calendar.getTime());
        if (!one.getLikesDate().equals(dateName)){
            return ApiResult.success(false);
        }
        return ApiResult.success(one.getIsLikes());
    }


    /**
     * 查看点赞数
     */
    @GetMapping("/get/like/numbers")
    public ApiResult<Integer> getLikeNumbers(String topicId){
        return ApiResult.success(bmsPostService.selectById(topicId).getLikes());
    }

    /**
     * 设置置顶
     */
    @PutMapping("/top")
    public ApiResult<BmsPost> topPost(String topicId){
        BmsPost bmsPost = bmsPostService.selectById(topicId);
        bmsPost.setTop(true);
        if (bmsPostService.updateById(bmsPost)){
            return ApiResult.success(bmsPost,"置顶成功");
        }
        return ApiResult.failed("置顶失败");
    }

    /**
     * 取消置顶
     */
    @PutMapping("/cancel/top")
    public ApiResult<BmsPost> cancelTopPost(String topicId){
        BmsPost bmsPost = bmsPostService.selectById(topicId);
        bmsPost.setTop(false );
        if (bmsPostService.updateById(bmsPost)){
            return ApiResult.success(bmsPost,"取消置顶成功");
        }
        return ApiResult.failed("取消置顶失败");
    }

}

