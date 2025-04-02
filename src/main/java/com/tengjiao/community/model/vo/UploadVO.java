package com.tengjiao.community.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Transient;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

/**
 * 上传头像vo
 *
 * @author 沈鸣杰
 * @since 2024-05-24 11:16
 */

@Data
public class UploadVO implements Serializable {
    @Transient
    MultipartFile file;
    String userId;

    public UploadVO(MultipartFile file, String userId) {
        this.file = file;
        this.userId = userId;
    }

    public UploadVO() {
    }
}
