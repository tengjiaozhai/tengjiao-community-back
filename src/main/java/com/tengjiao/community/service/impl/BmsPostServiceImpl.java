package com.tengjiao.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.tengjiao.community.mapper.BmsTagMapper;
import com.tengjiao.community.mapper.BmsTopicMapper;
import com.tengjiao.community.mapper.TjMessageMapper;
import com.tengjiao.community.mapper.UmsUserMapper;
import com.tengjiao.community.model.dto.CreateTopicDTO;
import com.tengjiao.community.model.entity.*;
import com.tengjiao.community.model.vo.PostVO;
import com.tengjiao.community.model.vo.ProfileVO;
import com.tengjiao.community.service.BmsPostService;
import com.tengjiao.community.service.BmsTagService;
import com.tengjiao.community.service.BmsTopicTagService;
import com.tengjiao.community.service.UmsUserService;
import com.vdurmont.emoji.EmojiParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


@Service
public class BmsPostServiceImpl extends ServiceImpl<BmsTopicMapper, BmsPost> implements BmsPostService {
    @Resource
    private BmsTagMapper bmsTagMapper;
    @Resource
    private UmsUserMapper umsUserMapper;

    @Autowired
    @Lazy
    private BmsTagService bmsTagService;

    @Autowired
    private UmsUserService umsUserService;

    @Autowired
    private BmsTopicTagService bmsTopicTagService;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private TjMessageMapper messageMapper;
    @Override
    public Page<PostVO> getList(Page<PostVO> page, String tab) {
        // 查询话题
        Page<PostVO> iPage = this.baseMapper.selectListAndPage(page, tab);
        // 查询话题的标签
        setTopicTags(iPage);
        return iPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BmsPost create(CreateTopicDTO dto, UmsUser user) {
        BmsPost topic1 = this.baseMapper.selectOne(new LambdaQueryWrapper<BmsPost>().eq(BmsPost::getTitle, dto.getTitle()));
        Assert.isNull(topic1, "话题已存在，请修改");

        // 封装
        BmsPost topic = BmsPost.builder()
                .userId(user.getId())
                .title(dto.getTitle())
                .content(EmojiParser.parseToAliases(dto.getContent()))
                .createTime(new Date())
                .build();
        this.baseMapper.insert(topic);

        // 用户积分增加
        int newScore = user.getScore() + 1;
        umsUserMapper.updateById(user.setScore(newScore));

        // 标签
        if (!ObjectUtils.isEmpty(dto.getTags())) {
            // 保存标签
            List<BmsTag> tags = bmsTagService.insertTags(dto.getTags());
            // 处理标签与话题的关联
            bmsTopicTagService.createTopicTag(topic.getId(), tags);
        }

        // 删除缓存
        redisTemplate.delete(user.getUsername());
        return topic;
    }

    @Override
    public Map<String, Object> viewTopic(String id) {
        Map<String, Object> map = new HashMap<>(16);
        BmsPost topic = this.baseMapper.selectById(id);
        Assert.notNull(topic, "当前话题不存在,或已被作者删除");
        // 查询话题详情
        topic.setView(topic.getView() + 1);
        this.baseMapper.updateById(topic);
        // emoji转码
        topic.setContent(EmojiParser.parseToUnicode(topic.getContent()));
        map.put("topic", topic);
        // 标签
        QueryWrapper<BmsTopicTag> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(BmsTopicTag::getTopicId, topic.getId());
        Set<String> set = new HashSet<>();
        for (BmsTopicTag articleTag : bmsTopicTagService.list(wrapper)) {
            set.add(articleTag.getTagId());
        }
        List<BmsTag> tags = bmsTagService.listByIds(set);
        map.put("tags", tags);

        // 作者

        ProfileVO user = umsUserService.getUserProfile(topic.getUserId());
        map.put("user", user);

        return map;
    }

    @Override
    public List<BmsPost> getRecommend(String id) {
        return this.baseMapper.selectRecommend(id);
    }
    @Override
    public Page<PostVO> searchByKey(String keyword, Page<PostVO> page) {
        // 查询话题
        Page<PostVO> iPage = this.baseMapper.searchByKey(page, keyword);
        // 查询话题的标签
        setTopicTags(iPage);
        return iPage;
    }

    @Override
    public BmsPost selectById(String id) {
        BmsPost bmsPost = this.baseMapper.selectById(id);
        return bmsPost;
    }

    @Override
    public Page<PostVO> getRefined(Page<PostVO> page) {
        Page<PostVO> iPage = this.baseMapper.getRefined(page);
        setTopicTags(iPage);
        return iPage;
    }

    /**
     * 查看收藏夹
     * @param userId
     * @param objectPage
     * @return
     */
    @Override
    public Page<PostVO> getCollects(String userId, Page<PostVO> page) {
        Page<PostVO> iPage = this.baseMapper.getCollects(userId,page);
        setTopicTags(iPage);
        return iPage;

    }

    @Override
    public List<PostVO> getPublished(String userId) {
        List<PostVO> page = baseMapper.selectPublished(userId);
        return page;
    }

    @Override
    public void tempSave(CreateTopicDTO dto) {
        if (dto != null){
            redisTemplate.opsForValue().set(dto.getUserId(),dto,30, TimeUnit.MINUTES);
        }
    }

    @Override
    public CreateTopicDTO getTempSave(String userName) {
        CreateTopicDTO dto = (CreateTopicDTO) redisTemplate.opsForValue().get(userName);
        redisTemplate.delete(userName);
        return dto;
    }

    @Override
    public List<BmsPost> suggest() {
        return baseMapper.suggest();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMessage(BmsPost bmsPost, String userId, String action) {
        UmsUser umsUser = umsUserService.getById(userId);
        TjMessage message = TjMessage.builder()
                .title(umsUser.getAlias()+action+"你的文章："+bmsPost.getTitle())
                .userId(bmsPost.getUserId())
                .createTime(new Date())
                .build();
        messageMapper.insert(message);
    }

    private void setTopicTags(Page<PostVO> iPage) {
        iPage.getRecords().forEach(topic -> {
            List<BmsTopicTag> topicTags = bmsTopicTagService.selectByTopicId(topic.getId());
            if (!topicTags.isEmpty()) {
                List<String> tagIds = topicTags.stream().map(BmsTopicTag::getTagId).collect(Collectors.toList());
                List<BmsTag> tags = bmsTagMapper.selectBatchIds(tagIds);
                topic.setTags(tags);
            }
        });
    }
}
