package com.neusoft.nep.mapper;

import com.neusoft.nep.entity.NepgUser;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface NepgUserMapper {
    int insert(NepgUser nepgUser);
    NepgUser selectById(Integer id);
    List<NepgUser> selectAll();
    long countAll();
    NepgUser selectByEmployeeCode(String employeeCode);
    List<NepgUser> selectByGridIdAndIsWorking(@Param("gridId") Integer gridId, @Param("isWorking") Integer isWorking);
    List<NepgUser> selectByGridIdInAndIsWorking(@Param("gridIds") List<Integer> gridIds, @Param("isWorking") Integer isWorking);
    int updateById(NepgUser nepgUser);
    int deleteById(Integer id);
}
