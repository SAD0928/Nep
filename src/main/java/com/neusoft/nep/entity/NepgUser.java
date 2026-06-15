package com.neusoft.nep.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NepgUser {
    private Integer id;
    private String employeeCode;
    private String password;
    private String realName;
    private String phone;
    private Integer gridId;
    private Integer isWorking;
    private Integer status;
    private LocalDateTime createTime;
}
