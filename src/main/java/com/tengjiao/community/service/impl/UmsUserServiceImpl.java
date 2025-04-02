package com.tengjiao.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.http.HttpProtocol;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.region.Region;
import com.tengjiao.community.common.exception.ApiAsserts;
import com.tengjiao.community.common.exception.ApiException;
import com.tengjiao.community.config.TencentOSSConfig;
import com.tengjiao.community.jwt.JwtUtil;
import com.tengjiao.community.mapper.BmsFollowMapper;
import com.tengjiao.community.mapper.BmsTopicMapper;
import com.tengjiao.community.mapper.TjMessageMapper;
import com.tengjiao.community.mapper.UmsUserMapper;
import com.tengjiao.community.model.dto.LoginDTO;
import com.tengjiao.community.model.dto.RegisterDTO;
import com.tengjiao.community.model.entity.BmsFollow;
import com.tengjiao.community.model.entity.BmsPost;
import com.tengjiao.community.model.entity.TjMessage;
import com.tengjiao.community.model.entity.UmsUser;
import com.tengjiao.community.model.vo.ProfileVO;
import com.tengjiao.community.service.UmsUserService;
import com.tengjiao.community.utils.MD5Utils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

/**
 * @program: tengjiao-community-backend
 * @description:
 * @author: smj
 * @create: 2021-11-28 09:50
 **/
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class UmsUserServiceImpl extends ServiceImpl<UmsUserMapper, UmsUser> implements UmsUserService {
    @Autowired
    private BmsTopicMapper bmsTopicMapper;
    @Autowired
    private BmsFollowMapper bmsFollowMapper;
    @Autowired
    private TencentOSSConfig tencentOSSConfig;
    @Autowired
    private TjMessageMapper messageMapper;
    @Override
    /** 
    * @Description: 注册用户 
    * @Param: [dto] 
    * @return: com.tengjiao.community.model.entity.UmsUser 
    * @Author: smj
    * @Date: 2021/11/28 
    */
    public UmsUser executeRegister(RegisterDTO dto) {
        //查询是否有相同用户名的用户
        LambdaQueryWrapper<UmsUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsUser::getUsername, dto.getName()).or().eq(UmsUser::getEmail, dto.getEmail());
        UmsUser umsUser = baseMapper.selectOne(wrapper);
        if (!ObjectUtils.isEmpty(umsUser)) {
            ApiAsserts.fail("账号或邮箱已存在！");
        }
        UmsUser addUser = UmsUser.builder()
                .username(dto.getName())
                .alias(dto.getName())
                .password(MD5Utils.getPwd(dto.getPass()))
                .email(dto.getEmail())
                .createTime(new Date())
                .status(true)
                .build();
        baseMapper.insert(addUser);

        return addUser;
    }

    @Override
    public UmsUser getUserByUsername(String username) {
        return baseMapper.selectOne(new LambdaQueryWrapper<UmsUser>().eq(UmsUser::getUsername, username));
    }
    @Override
    public String executeLogin(LoginDTO dto) {
        String token = null;
        try {
            UmsUser user = getUserByUsername(dto.getUsername());
            String encodePwd = MD5Utils.getPwd(dto.getPassword());
//            String encodePwd = dto.getPassword();
            if(!encodePwd.equals(user.getPassword()))
            {
                throw new Exception("密码错误");
            }
            token = JwtUtil.generateToken(String.valueOf(user.getUsername()));
        } catch (Exception e) {
            log.warn("用户不存在or密码验证失败=======>{}", dto.getUsername());
        }
        return token;
    }
    @Override
    public ProfileVO getUserProfile(String id) {
        ProfileVO profile = new ProfileVO();
        UmsUser user = baseMapper.selectById(id);
        BeanUtils.copyProperties(user, profile);
        // 用户文章数
        int count = bmsTopicMapper.selectCount(new LambdaQueryWrapper<BmsPost>().eq(BmsPost::getUserId, id));
        profile.setTopicCount(count);

        // 粉丝数
        int followers = bmsFollowMapper.selectCount((new LambdaQueryWrapper<BmsFollow>().eq(BmsFollow::getParentId, id)));
        profile.setFollowerCount(followers);

        return profile;
    }

    @Override
    public String uploadAvatar(MultipartFile file,String userId) throws IOException {
        COSCredentials cred = new BasicCOSCredentials(tencentOSSConfig.getSecretId(), tencentOSSConfig.getSecretKey());
// 2 设置 bucket 的地域, COS 地域的简称请参见 https://cloud.tencent.com/document/product/436/6224
// clientConfig 中包含了设置 region, https(默认 http), 超时, 代理等 set 方法, 使用可参见源码或者常见问题 Java SDK 部分。
        Region region = new Region(tencentOSSConfig.getRegion());
        ClientConfig clientConfig = new ClientConfig(region);
// 这里建议设置使用 https 协议
// 从 5.6.54 版本开始，默认使用了 https
        clientConfig.setHttpProtocol(HttpProtocol.https);
// 3 生成 cos 客户端。
        COSClient cosClient = new COSClient(cred, clientConfig);
        // 指定要上传的文件
        InputStream inputStream = file.getInputStream();
// 指定文件将要存放的存储桶
        String bucketName = tencentOSSConfig.getBucketName();
// 指定文件上传到 COS 上的路径，即对象键。例如对象键为 folder/picture.jpg，则表示将文件 picture.jpg 上传到 folder 路径下
        String originalFilename = file.getOriginalFilename();
        // 获取文件类型
        String type = originalFilename.substring(originalFilename.lastIndexOf("."));
        String key = "beijixing/"+ System.currentTimeMillis() + type;
        PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, key, inputStream,null);
        PutObjectResult putObjectResult = cosClient.putObject(putObjectRequest);
        // 成功直接更新
        if (!StringUtils.isEmpty(putObjectResult.getDateStr())){
            String result = tencentOSSConfig.getUrl() + "/" + key;
            // 没有userId不更新
            if (!StringUtils.isEmpty(userId)){
                baseMapper.update(null,
                        Wrappers.lambdaUpdate(UmsUser.class)
                                .set(UmsUser::getAvatar,result)
                                .eq(UmsUser::getId,userId)
                );
            }
            return result;
        }else {
            throw new ApiException("上传失败");
        }
    }

    @Override
    public void prohibit(String userId) {
        baseMapper.update(null,
                Wrappers.lambdaUpdate(UmsUser.class)
                        .set(UmsUser::getStatus,false)
                        .eq(UmsUser::getId,userId)
        );

        TjMessage message = TjMessage.builder()
                .title("禁言")
                .content("你已经被禁言，禁止发表文章和评论")
                .userId(userId)
                .createTime(new Date())
                .build();
        messageMapper.insert(message);
    }

    @Override
    public void permit(String userId) {
        baseMapper.update(null,
                Wrappers.lambdaUpdate(UmsUser.class)
                        .set(UmsUser::getStatus,true)
                        .eq(UmsUser::getId,userId)
        );

        TjMessage message = TjMessage.builder()
                .title("解除禁言")
                .content("你已经被解除禁言，可以发表文章和评论")
                .userId(userId)
                .createTime(new Date())
                .build();
        messageMapper.insert(message);
    }

    @Override
    public List<TjMessage> message(String userId) {
        return messageMapper.selectList(
                Wrappers.lambdaQuery(TjMessage.class)
                        .eq(TjMessage::getUserId,userId)
        );
    }

    @Override
    public List<UmsUser> listByName(String userName) {
        return baseMapper.selectList(
                Wrappers.lambdaQuery(UmsUser.class)
                        .like(!StringUtils.isEmpty(userName),UmsUser::getAlias,userName)
        );
    }


}
