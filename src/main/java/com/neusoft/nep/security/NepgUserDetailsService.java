package com.neusoft.nep.security;

import com.neusoft.nep.entity.NepgUser;
import com.neusoft.nep.mapper.NepgUserMapper;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;

@Service
public class NepgUserDetailsService implements UserDetailsService {

    @Resource
    private NepgUserMapper nepgUserMapper;

    @Override
    public UserDetails loadUserByUsername(String employeeCode) throws UsernameNotFoundException {
        NepgUser user = nepgUserMapper.selectByEmployeeCode(employeeCode);
        if (user == null || user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户不存在或已被禁用");
        }
        return new User(employeeCode, user.getPassword(),
            true, true, true, true, Collections.emptyList());
    }
}
