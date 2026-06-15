package com.neusoft.nep.mapper;

import com.neusoft.nep.entity.AqiMeasurement;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AqiMeasurementMapper {
    int insert(AqiMeasurement measurement);
    AqiMeasurement selectById(Integer id);
    List<AqiMeasurement> selectAll();
    long countAll();
    AqiMeasurement selectByAssignmentId(Integer assignmentId);
    long countByAqiLevel(Integer aqiLevel);
    long countByAqiLevelLe(Integer aqiLevel);
    long countByAqiLevelGe(Integer aqiLevel);
    long countByMeasureTimeBetweenAndAqiLevelGe(@Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime,
                                                 @Param("aqiLevel") Integer aqiLevel);
    long countByCreateTimeBetweenAndAqiLevelGe(@Param("startTime") LocalDateTime startTime,
                                                @Param("endTime") LocalDateTime endTime,
                                                @Param("aqiLevel") Integer aqiLevel);
    int updateById(AqiMeasurement measurement);
    int deleteById(Integer id);
}
