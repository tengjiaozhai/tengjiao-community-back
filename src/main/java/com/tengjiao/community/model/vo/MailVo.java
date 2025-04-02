package com.tengjiao.community.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.Date;

/**
 * @program: tengjiao-community-backend
 * @description: TODO
 * @author: smj
 * @create: 2022-02-23 08:48
 **/
@Data
public class MailVo implements Serializable {

        private static final long serialVersionUID = 1L;

        private String id;
        private String from;
        private String to;
        private String subject;
        private String text;
        private Date sentDate;
        private String cc;
        private String bcc;
        private String status;
        private String error;
        @JsonIgnore
        private MultipartFile[] multipartFiles;
}
