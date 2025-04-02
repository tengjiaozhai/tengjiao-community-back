package com.tengjiao.community.controller;

import com.tengjiao.community.common.api.ApiResult;
import com.tengjiao.community.model.vo.MailVo;
import com.tengjiao.community.service.MailService;
import com.tengjiao.community.utils.VerifyCodeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * @program: tengjiao-community-backend
 * @description: TODO
 * @author: smj
 * @create: 2022-02-23 08:55
 **/
@RestController
public class MailController {

    @Autowired
    private MailService mailService;


    @GetMapping("/")
    public ModelAndView index() {
        ModelAndView mv = new ModelAndView("mail/sendMail");
        mv.addObject("from", mailService.getMailSendFrom());
        return mv;
    }

    /**
     * 发送邮件
     * @param mailVo
     * @param files
     * @return
     */
    @PostMapping("/mail/send")
    public ApiResult<MailVo> sendMail( MailVo mailVo, MultipartFile[] files) {
        mailVo.setText("你的验证码是："+mailVo.getText());
        mailVo.setMultipartFiles(files);
        if (mailVo.getText()!=null){
            mailService.sendMail(mailVo);
            return ApiResult.success(null,"发送成功");
        }
        return ApiResult.failed("发送失败");

    }

    /**
     * 获取邮箱验证码 （不需要塞入图片）
     * @param session
     * @throws IOException
     */
    @GetMapping("/getCaptcha")
    public ApiResult getCaptcha(HttpSession session) throws IOException {
        // 生成验证码
        String code = VerifyCodeUtils.generateVerifyCode(8);
        System.out.println(code);
        //验证码放入session
        session.setAttribute("captcha", code);
        return ApiResult.success(code,"获取成功");
    }

}
