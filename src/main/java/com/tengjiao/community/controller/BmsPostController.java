package com.tengjiao.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.tengjiao.community.common.api.ApiResult;
import com.tengjiao.community.model.dto.CreateTopicDTO;
import com.tengjiao.community.model.entity.BmsPost;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.model.vo.PostVO;
import com.tengjiao.community.service.BmsPostService;
import com.tengjiao.community.service.UmsUserService;
import com.vdurmont.emoji.EmojiParser;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.tengjiao.community.jwt.JwtUtil.USER_NAME;


@RestController
@RequestMapping("/post")
public class BmsPostController extends BaseController {
    @Resource
    private BmsPostService iBmsPostService;
    @Resource
    private UmsUserService umsUserService;

    @GetMapping("/list")
    /**
    * @Description: list
    * @Param: [tab, pageNo, pageSize]
    * @return: com.tengjiao.community.common.api.ApiResult<com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.tengjiao.community.model.vo.PostVO>>
    * @Author: smj
    * @Date: 2021/11/29
    */
    public ApiResult<Page<PostVO>> list(@RequestParam(value = "tab", defaultValue = "latest") String tab,
                                        @RequestParam(value = "pageNo", defaultValue = "1")  Integer pageNo,
                                        @RequestParam(value = "size", defaultValue = "10") Integer pageSize) {
        Page<PostVO> list = iBmsPostService.getList(new Page<>(pageNo, pageSize), tab);
        return ApiResult.success(list);
    }

    @RequestMapping(value = "/create", method = RequestMethod.POST)
    public ApiResult<BmsPost> create(@RequestHeader(value = USER_NAME) String userName
            , @RequestBody CreateTopicDTO dto) {
        UmsUser user = umsUserService.getUserByUsername(userName);
        BmsPost topic = iBmsPostService.create(dto, user);
        return ApiResult.success(topic);
    }
    @GetMapping()
    public ApiResult<Map<String, Object>> view(@RequestParam("id") String id) {
        Map<String, Object> map = iBmsPostService.viewTopic(id);
        return ApiResult.success(map);
    }

    @GetMapping("/recommend")
    public ApiResult<List<BmsPost>> getRecommend(@RequestParam("topicId") String id) {
        List<BmsPost> topics = iBmsPostService.getRecommend(id);
        return ApiResult.success(topics);
    }

    @PostMapping("/update")
    public ApiResult<BmsPost> update(@RequestHeader(value = USER_NAME) String userName, @Valid @RequestBody BmsPost post) {
        UmsUser umsUser = umsUserService.getUserByUsername(userName);
        Assert.isTrue(umsUser.getId().equals(post.getUserId()), "非本人无权修改");
        post.setModifyTime(new Date());
        post.setContent(EmojiParser.parseToAliases(post.getContent()));
        iBmsPostService.updateById(post);
        return ApiResult.success(post);
    }

    @DeleteMapping("/delete/{id}")
    public ApiResult<String> delete(@RequestHeader(value = USER_NAME) String userName, @PathVariable("id") String id) {
        UmsUser umsUser = umsUserService.getUserByUsername(userName);
        BmsPost byId = iBmsPostService.getById(id);
        Assert.notNull(byId, "来晚一步，话题已不存在");
        Assert.isTrue(byId.getUserId().equals(umsUser.getId()) || umsUser.getRoleId() == 1, "你为什么可以删除别人的话题？？？");
        iBmsPostService.removeById(id);
        return ApiResult.success(null,"删除成功");
    }


    /**
     * 暂存
     * @param dto 实体
     * @return 结果
     */
    @PostMapping(value = "/tempSave")
    public ApiResult<?> tempSave(@RequestBody CreateTopicDTO dto) {
        iBmsPostService.tempSave(dto);
        return ApiResult.success();
    }

    /**
     * 获取暂存的帖子
     * @param userName 用户名
     * @return 结果
     */
    @GetMapping(value = "/get/tempSave")
    public ApiResult<CreateTopicDTO> getTempSave(@RequestParam String userName
            ) {
        CreateTopicDTO dto = iBmsPostService.getTempSave(userName);
        return ApiResult.success(dto);
    }


    /**
     * 查看推荐
     * @return 推荐结果
     */
    @GetMapping("/suggest")
    public ApiResult<List<BmsPost>> suggest() {
        List<BmsPost> suggest = iBmsPostService.suggest();
        return ApiResult.success(suggest);
    }
}
