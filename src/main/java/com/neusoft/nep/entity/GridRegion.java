package com.neusoft.nep.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GridRegion {
    private Integer id;
    private String province;
    private String city;
    private String cityCode;
    private Integer isCapital;
    private Integer isActive;
    private LocalDateTime createTime;
}
