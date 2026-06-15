package com.neusoft.nep.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskAssignment {
    private Integer id;
    private Integer reportId;
    private Integer gridUserId;
    private Integer assignType;
    private Integer assignBy;
    private LocalDateTime assignTime;
}
