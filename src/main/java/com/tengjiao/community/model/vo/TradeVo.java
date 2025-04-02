package com.tengjiao.community.model.vo;

import lombok.Data;
import lombok.ToString;
import java.math.BigDecimal;

/**
 * @Author: GJY
 * @Date: 2022/12/10 7:43
 */
@Data
@ToString
public class TradeVo {
    /**
     *商户订单号
     */
    private String outTradeNo;
    /**
     * *
     * 订单总金额
     */
    private BigDecimal totalAmount;
    /**
     * *
     * 买家支付宝用户ID
     */
    private String  buyerId;
    /**
     * *
     * 订单标题
     */
    private String subject;

    /**
     * 支付宝交易号
     */
    private String tradeNo;

    /**
     * 退款金额
     */
    private String refundAmount;

    /**
     * 退款请求号
     */
    private String outRequestNo;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 数量
     */
    private Integer number;

    /**
     * 优惠
     */
    private BigDecimal discount;

    /**
     * 商品id
     */
    private String goodsId;
    /**
     * 商品名称
     */
    private  String goodName;
}
