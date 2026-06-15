package com.neusoft.nep.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SupervisionReport {
    private Integer id;
    private Integer userId;
    private Integer gridId;
    private String addressDetail;
    private Integer visualStatus;
    private Integer smellStatus;
    private Integer bodyStatus;
    private String surrounding;
    private Integer estimatedLevel;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}
