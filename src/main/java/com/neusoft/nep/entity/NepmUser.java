package com.neusoft.nep.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NepmUser {
    private Integer id;
    private String employeeCode;
    private String password;
    private String realName;
    private Integer status;
    private LocalDateTime createTime;
}
