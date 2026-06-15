package com.neusoft.nep.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AqiMeasurement {
    private Integer id;
    private Integer assignmentId;
    private Integer gridUserId;
    private Integer pm25Level;
    private Integer so2Level;
    private Integer coLevel;
    private Integer aqiLevel;
    private String remark;
    private LocalDateTime measureTime;
    private LocalDateTime createTime;
}
