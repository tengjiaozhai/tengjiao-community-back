package com.tengjiao.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.tengjiao.community.common.api.ApiResult;
import com.tengjiao.community.model.entity.BmsBillboard;
import com.tengjiao.community.service.BmsBillboardService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @program: tengjiao-community-backend
 * @description:
 * @author: smj
 * @create: 2021-11-26 21:40
 **/
@RestController
@RequestMapping("/billboard")
@CrossOrigin
public class BmsBillboardController extends BaseController{

    @Resource
    private BmsBillboardService bmsBillboardService;

    @RequestMapping("/list")
    /**
    * @Description: getlist
    * @Param: []
    * @return: com.tengjiao.community.common.api.ApiResult<com.tengjiao.community.model.entity.BmsBillboard>
    * @Author: smj
    * @Date: 2021/11/26
    */
    public ApiResult<BmsBillboard> getlist(){
        List<BmsBillboard> list = bmsBillboardService.list(
                new LambdaQueryWrapper<BmsBillboard>().eq(BmsBillboard::isShow,true)
        );
        return ApiResult.success(list.get(list.size() -1));
    }
}
