package com.tengjiao.community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tengjiao.community.model.dto.LoginDTO;
import com.tengjiao.community.model.dto.RegisterDTO;
import com.tengjiao.community.model.entity.TjMessage;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.model.vo.ProfileVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @program: tengjiao-community-backend
 * @description:
 * @author: smj
 * @create: 2021-11-28 09:49
 **/
public interface UmsUserService extends IService<UmsUser> {
    /**
    * @Description: 注册功能
    * @Param: dto
    * @return:
    * @Author: smj
    * @Date: 2021/11/28
    */
    UmsUser executeRegister(RegisterDTO dto);
    /**
     * 获取用户信息
     *
     * @param username
     * @return dbUser
     */
    UmsUser getUserByUsername(String username);
    /**
     * 用户登录
     *
     * @param dto
     * @return 生成的JWT的token
     */
    String executeLogin(LoginDTO dto);
    /**
     * 获取用户信息
     *
     * @param id 用户ID
     * @return
     */
    ProfileVO getUserProfile(String id);


    String uploadAvatar(MultipartFile file,String userId) throws IOException;

    /**
     * 禁言
     * @param userId 用户id
     */
    void prohibit(String userId);

    /**
     * 解除禁言
     * @param userId 用户id
     */
    void permit(String userId);

    /**
     * 根据id查询消息列表
     * @param userId 用户id
     * @return 结果
     */
    List<TjMessage> message(String userId);

    /**
     * 用户列表
     * @param userName 用户名称
     * @return 列表
     */
    List<UmsUser> listByName(String userName);
}
