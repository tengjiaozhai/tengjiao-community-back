package com.tengjiao.community.config;

import com.alipay.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

@Configuration
@PropertySource("classpath:application-dev.yaml")

public class AliPayClientConfig {

    @Autowired
    private Environment config;

    @Bean
    public AlipayClient alipayClient() throws AlipayApiException {
        AlipayConfig alipayConfig = new AlipayConfig();
        alipayConfig.setServerUrl(config.getProperty("alipay.gateway-url"));
        alipayConfig.setAppId(config.getProperty("alipay.app-id"));
        alipayConfig.setPrivateKey(config.getProperty("alipay.merchant-private-key"));
        alipayConfig.setFormat(AlipayConstants.FORMAT_JSON);
        alipayConfig.setCharset(AlipayConstants.CHARSET_UTF8);
        alipayConfig.setAlipayPublicKey(config.getProperty("alipay.ali-pay-public-key"));
        alipayConfig.setSignType(AlipayConstants.SIGN_TYPE_RSA2);


        //构造client
        return new DefaultAlipayClient(alipayConfig);
    }
}
