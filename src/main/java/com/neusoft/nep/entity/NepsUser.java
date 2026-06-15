package com.neusoft.nep.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NepsUser {
    private Integer id;
    private String phone;
    private String password;
    private String realName;
    private Integer age;
    private Integer gender;
    private Integer gridId;
    private String addressDetail;
    private Integer status;
    private LocalDateTime createTime;
}
