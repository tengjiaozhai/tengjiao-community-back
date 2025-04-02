package com.tengjiao.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tengjiao.community.model.dto.CreateTopicDTO;
import com.tengjiao.community.model.entity.BmsPost;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.model.vo.PostVO;


import java.util.List;
import java.util.Map;


public interface BmsPostService extends IService<BmsPost> {

    /**
     * 获取首页话题列表
     *
     * @param page
     * @param tab
     * @return
     */
    Page<PostVO> getList(Page<PostVO> page, String tab);
    /**
     * 发布
     *
     * @param dto
     * @param principal
     * @return
     */
    BmsPost create(CreateTopicDTO dto, UmsUser principal);

    /**
     * 查看话题详情
     *
     * @param id
     * @return
     */
    Map<String, Object> viewTopic(String id);
    /**
     * 获取随机推荐10篇
     *
     * @param id
     * @return
     */
    List<BmsPost> getRecommend(String id);
    /**
     * 关键字检索
     *
     * @param keyword
     * @param page
     * @return
     */
    Page<PostVO> searchByKey(String keyword, Page<PostVO> page);

    /**
     * 查找当前帖子
     * @param id
     * @return
     */
    BmsPost selectById(String id);

    /**
     * 查找精华帖
     * @param objectPage
     * @return
     */
    Page<PostVO> getRefined(Page<PostVO> page);

    Page<PostVO> getCollects(String userId, Page<PostVO> page);

    List<PostVO> getPublished(String userId);

    /**
     * 暂存信息
     * @param dto 实体
     */
    void tempSave(CreateTopicDTO dto);

    /**
     * 获取暂存的帖子
     * @param userName 用户名
     * @return 结果
     */
    CreateTopicDTO getTempSave(String userName);

    /**
     * 查看推荐
     * @return 推荐结果
     */
    List<BmsPost> suggest();

    /**
     * 添加消息
     * @param bmsPost 文章
     * @param userId 用户id
     * @param action  动作
     */
    void addMessage(BmsPost bmsPost, String userId, String action);
}
