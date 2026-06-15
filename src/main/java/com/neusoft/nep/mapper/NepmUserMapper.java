package com.neusoft.nep.mapper;

import com.neusoft.nep.entity.NepmUser;
import java.util.List;

public interface NepmUserMapper {
    int insert(NepmUser nepmUser);
    NepmUser selectById(Integer id);
    List<NepmUser> selectAll();
    long countAll();
    NepmUser selectByEmployeeCode(String employeeCode);
    int updateById(NepmUser nepmUser);
    int deleteById(Integer id);
}
