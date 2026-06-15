package com.neusoft.nep.mapper;

import com.neusoft.nep.entity.NepsUser;
import java.util.List;

public interface NepsUserMapper {
    int insert(NepsUser nepsUser);
    NepsUser selectById(Integer id);
    List<NepsUser> selectAll();
    long countAll();
    NepsUser selectByPhone(String phone);
    int updateById(NepsUser nepsUser);
    int deleteById(Integer id);
}
