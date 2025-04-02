package com.tengjiao.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tengjiao.community.common.api.ApiResult;
import com.tengjiao.community.common.exception.ApiAsserts;
import com.tengjiao.community.model.dto.LoginDTO;
import com.tengjiao.community.model.dto.RegisterDTO;
import com.tengjiao.community.model.entity.BmsFollow;
import com.tengjiao.community.model.entity.BmsPost;
import com.tengjiao.community.model.entity.TjMessage;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.service.BmsPostService;
import com.tengjiao.community.service.UmsUserService;
import com.tengjiao.community.utils.MD5Utils;
import com.tengjiao.community.utils.VerifyCodeUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import java.io.IOException;
import java.util.*;

import static com.tengjiao.community.jwt.JwtUtil.USER_NAME;

/**
 * @program: tengjiao-community-backend
 * @description:
 * @author: smj
 * @create: 2021-11-28 09:48
 **/
@RestController
@RequestMapping("/user")
@CrossOrigin
public class UmsUserController {
    @Resource
    private BmsPostService bmsPostService;
    @Resource
    private UmsUserService umsUserService;


    @RequestMapping("/getImage")
    public void getImage(HttpSession session, HttpServletResponse response) throws IOException {
        // 生成验证码
        String code = VerifyCodeUtils.generateVerifyCode(8);
        System.out.println(code);
        //验证码放入session
        session.setAttribute("code", code);
    }


    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public ApiResult<Map<String, Object>> register(@Valid @RequestBody RegisterDTO dto){
        UmsUser umsUser = umsUserService.executeRegister(dto);
        if (ObjectUtils.isEmpty(umsUser)){
            return ApiResult.failed("账号注册失败");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("user",umsUser);
        return ApiResult.success(map);
    }

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public ApiResult<Map<String, String>> login(@RequestBody LoginDTO dto) {
        String token = umsUserService.executeLogin(dto);
        if (org.springframework.util.ObjectUtils.isEmpty(token)) {
            return ApiResult.failed("账号密码错误");
        }
        Map<String, String> map = new HashMap<>(16);
        map.put("token", token);
        return ApiResult.success(map, "登录成功");
    }

    /**
     * 获取当前用户信息
     * @param userName
     * @return
     */
    @RequestMapping(value = "/info", method = RequestMethod.GET)
    public ApiResult<UmsUser> getUser(@RequestHeader(value = USER_NAME,defaultValue = "noFund") String userName) {
        UmsUser user = umsUserService.getUserByUsername(userName);
        return ApiResult.success(user);
    }

    @RequestMapping(value = "/logout", method = RequestMethod.GET)
    public ApiResult<Object> logOut() {
        return ApiResult.success(null, "注销成功");
    }

    @GetMapping("/{username}")
    public ApiResult<Map<String, Object>> getUserByName(@PathVariable("username") String username,
                                                        @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                        @RequestParam(value = "size", defaultValue = "10") Integer size) {
        Map<String, Object> map = new HashMap<>(16);
        UmsUser user = umsUserService.getUserByUsername(username);
        Assert.notNull(user, "用户不存在");
        Page<BmsPost> page = bmsPostService.page(new Page<>(pageNo, size),
                new LambdaQueryWrapper<BmsPost>().eq(BmsPost::getUserId, user.getId()));
        map.put("user", user);
        map.put("topics", page);
        return ApiResult.success(map);
    }
    @PostMapping("/update")
    public ApiResult<UmsUser> updateUser(@RequestBody UmsUser umsUser) {
        umsUserService.updateById(umsUser);
        return ApiResult.success(umsUser);
    }


    @GetMapping("/modifyPwd")
    public ApiResult<Object> modifyPwd(@RequestParam("username") String username,
                                       @RequestParam("oldPwd") String oldPwd,
                                       @RequestParam("newPwd") String newPwd) {
        UmsUser user = umsUserService.getUserByUsername(username);
         if(user.getPassword().equals(MD5Utils.getPwd(oldPwd))){
            user.setPassword(MD5Utils.getPwd(newPwd));
            umsUserService.updateById(user);
            return ApiResult.success(user);
        }
        else {
            return ApiResult.failed("密码错误");
        }
    }

    /**
     * 签到
     */
    @GetMapping("/sign/{userId}")
    public ApiResult<Object> handleFollow(@PathVariable("userId") String parentId) {
        UmsUser one = umsUserService.getOne(new LambdaQueryWrapper<UmsUser>()
                .eq(UmsUser::getId, parentId));
        one.setScore(one.getScore()+1);
        one.setHasSign(true);
        one.setSignDate(new Date().getDate());
        if (umsUserService.updateById(one)){
            return ApiResult.success(one,"签到成功");
        }
        return ApiResult.failed("你已经签到过了");
    }

    /**
     * 校验签到是否隔天
     */
    @GetMapping("/validate/{userId}")
    public ApiResult<Boolean> isFollow(@PathVariable("userId") String userId) {
        UmsUser one = umsUserService.getOne(new LambdaQueryWrapper<UmsUser>()
                .eq(UmsUser::getId, userId));
        if (one.getSignDate()!=new Date().getDate()){
            return ApiResult.success(false);
        } 
        return ApiResult.success(true);
    }

    /**
     * 更新邮箱
     * @param umsUser
     * @return
     */
    @PostMapping("/update/email")
    public ApiResult<UmsUser> updateEmail(@RequestBody UmsUser umsUser) {
        umsUserService.updateById(umsUser);
        return ApiResult.success(umsUser);
    }



    /**
     * 用户头像上传
     * @param file 文件
     * @return 图片地址
     */
    @PostMapping("/upload/image")
    public ApiResult<String> uploadImage(@RequestParam("file") MultipartFile file,@RequestParam("userId") String userId) throws IOException {
        String url = umsUserService.uploadAvatar(file,userId);
        return ApiResult.success(url);
    }

    /**
     * 富文本图片上传
     * @param file 文件
     * @return 图片地址
     */
    @PostMapping("/edit/image")
    public ApiResult<Map<String, Object>> editImage(@RequestParam("file") MultipartFile file) throws IOException {
        Map<String, Object> response = new HashMap<>();

        try {
            // 假设图片已成功保存，并返回图片路径
            String url = umsUserService.uploadAvatar(file,null);

            // 创建返回的JSON对象
            response.put("code", 200);

            Map<String, String> data = new HashMap<>();
            data.put("filename", file.getOriginalFilename());
            data.put("filepath", url);

            response.put("data", data);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "图片上传失败");
            response.put("data", new HashMap<>()); // 确保有data字段
        }
        return ApiResult.success(response);
    }

    /**
     * 禁言
     * @param userId 用户id
     */
    @GetMapping("/prohibit/{userId}")
    public ApiResult<?> prohibit(@PathVariable("userId") String userId) {
        umsUserService.prohibit(userId);
        return ApiResult.success(0);
    }

    /**
     * 解除禁言
     * @param userId 用户id
     */
    @GetMapping("/permit/{userId}")
    public ApiResult<?> permit(@PathVariable("userId") String userId) {
        umsUserService.permit(userId);
        return ApiResult.success(1);
    }

    /**
     * 根据id查询消息列表
     * @param userId 用户id
     * @return 结果
     */
    @GetMapping("/message/{userId}")
    public ApiResult<List<TjMessage>> message(@PathVariable("userId") String userId) {
        List<TjMessage> data = umsUserService.message(userId);
        return ApiResult.success(data);
    }

    /**
     * 用户列表
     * @param userName 用户名称
     * @return 列表
     */
    @GetMapping("/list/username")
    public ApiResult<List<UmsUser>> listByName(@RequestParam(value = "userName",required = false) String userName) {
        List<UmsUser> data = umsUserService.listByName(userName);
        return ApiResult.success(data);
    }
}
