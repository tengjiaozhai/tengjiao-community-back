package com.tengjiao.community.controller;

import com.tengjiao.community.common.api.ApiResult;
import com.tengjiao.community.model.entity.BmsPromotion;
import com.tengjiao.community.service.BmsPromotionService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @program: tengjiao-community-backend
 * @description:
 * @author: smj
 * @create: 2021-11-27 19:46
 **/
@RestController
@RequestMapping("/promotion")
@CrossOrigin
public class BmsPromotionController {

    @Resource
    private BmsPromotionService bmsPromotionService;

    @RequestMapping("/all")
    /** 
    * @Description: all 
    * @Param: [] 
    * @return: com.tengjiao.community.common.api.ApiResult<java.util.List<com.tengjiao.community.model.entity.BmsPromotion>> 
    * @Author: smj
    * @Date: 2021/11/27 
    */ 
    public ApiResult<List<BmsPromotion>> all(){
        List<BmsPromotion> list = bmsPromotionService.list();
        return ApiResult.success(list);
    }
}
