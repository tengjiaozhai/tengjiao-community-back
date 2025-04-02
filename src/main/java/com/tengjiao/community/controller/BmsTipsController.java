package com.tengjiao.community.controller;

import com.tengjiao.community.common.api.ApiResult;
import com.tengjiao.community.model.entity.BmsTips;
import com.tengjiao.community.service.BmsTipsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @program: tengjiao-community-backend
 * @description:
 * @author: smj
 * @create: 2021-11-27 16:32
 **/
@RestController
@RequestMapping("/tip")
@CrossOrigin
public class BmsTipsController {
    
    @Resource
    private BmsTipsService bmsTipsService;
    
    @RequestMapping("today")
    /**
    * @Description: getTipToday 
    * @Param: [] 
    * @return: com.tengjiao.community.common.api.ApiResult<com.tengjiao.community.model.entity.BmsTips> 
    * @Author: smj
    * @Date: 2021/11/27 
    */ 
    public ApiResult<BmsTips> getTipToday(){
        BmsTips randomTip = bmsTipsService.getRandomTip();
        return ApiResult.success(randomTip);
    }
}
