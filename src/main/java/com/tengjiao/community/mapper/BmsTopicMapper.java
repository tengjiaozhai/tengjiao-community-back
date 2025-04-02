package com.tengjiao.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.tengjiao.community.model.entity.BmsPost;
import com.tengjiao.community.model.vo.PostVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BmsTopicMapper extends BaseMapper<BmsPost> {
    /**
     * 分页查询首页话题列表
     * <p>
     *
     * @param page
     * @param tab
     * @return
     */
    Page<PostVO> selectListAndPage(@Param("page") Page<PostVO> page, @Param("tab") String tab);

    /**
     * 获取详情页推荐
     *
     * @param id
     * @return
     */
    List<BmsPost> selectRecommend(@Param("id") String id);
    /**
     * 全文检索
     *
     * @param page
     * @param keyword
     * @return
     */
    Page<PostVO> searchByKey(@Param("page") Page<PostVO> page, @Param("keyword") String keyword);

    /**
     * 获取精华帖
     * @param page
     * @return
     */
    Page<PostVO> getRefined(@Param("page") Page<PostVO> page);


    Page<PostVO> getCollects(String userId,@Param("page") Page<PostVO> page);

    List<PostVO> selectPublished(@Param("userId") String userId);

    /**
     * 查看推荐
     * @return 推荐结果
     */
    List<BmsPost> suggest();
}
