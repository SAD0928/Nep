package com.neusoft.nep.mapper;

import com.neusoft.nep.entity.SupervisionReport;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface SupervisionReportMapper {
    int insert(SupervisionReport report);
    SupervisionReport selectById(Integer id);
    List<SupervisionReport> selectAll();
    long countAll();
    List<SupervisionReport> selectByCondition(@Param("userId") Integer userId, @Param("status") Integer status,
                                              @Param("level") Integer level, @Param("gridId") Integer gridId);
    long countByCondition(@Param("userId") Integer userId, @Param("status") Integer status,
                          @Param("level") Integer level, @Param("gridId") Integer gridId);
    long countByGridIdAndAddress(@Param("gridId") Integer gridId, @Param("addressDetail") String addressDetail);
    int updateById(SupervisionReport report);
    int deleteById(Integer id);
}
