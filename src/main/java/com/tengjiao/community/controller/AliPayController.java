package com.tengjiao.community.controller;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.tengjiao.community.common.api.ApiResult;
import com.tengjiao.community.config.AliPayClientConfig;
import com.tengjiao.community.model.vo.TradeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * 支付宝支付
 *
 * @author 沈鸣杰
 * @since 2023-02-23-21:55
 */
@RestController
@RequestMapping("/alipay")
public class AliPayController {

    @Autowired
    private AlipayClient alipayClient;

    // 下单并支付
    @PostMapping("/tradePages")
    public String tradePages(@RequestBody TradeVo tradeVo) throws AlipayApiException {

        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl("");
        request.setReturnUrl("");
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", System.currentTimeMillis()+ UUID.randomUUID().toString().substring(6));
        bizContent.put("total_amount", tradeVo.getTotalAmount());
        bizContent.put("subject", tradeVo.getSubject());
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");

        request.setBizContent(bizContent.toString());
        AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
        if(response.isSuccess()){
            return response.getBody();
        } else {
            return "调用失败";
        }
    }

    // 交易退款
    @PostMapping("/tradeRefund")
    public ApiResult<String> tradeRefund(@RequestBody TradeVo tradeVo) throws AlipayApiException {


        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
        JSONObject bizContent = new JSONObject();
        bizContent.put("trade_no", tradeVo.getTradeNo());
        bizContent.put("refund_amount", tradeVo.getRefundAmount());
        bizContent.put("out_request_no", tradeVo.getOutRequestNo());



        request.setBizContent(bizContent.toString());
        AlipayTradeRefundResponse response = alipayClient.execute(request);
        if(response.isSuccess()){
            return ApiResult.success(null,"退款成功");
        } else {
            return ApiResult.failed("退款失败");
        }
    }

    //交易查询
    @PostMapping("/tradeQuery")
    public ApiResult<String> tradeQuery(@RequestBody TradeVo tradeVo) throws AlipayApiException {
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no",tradeVo.getOutTradeNo());
        request.setBizContent(bizContent.toString());
        AlipayTradeQueryResponse response = alipayClient.execute(request);
        if(response.isSuccess()){
            return ApiResult.success(response.getBody());
        } else {
            return ApiResult.failed("没有此订单");
        }
    }
}
