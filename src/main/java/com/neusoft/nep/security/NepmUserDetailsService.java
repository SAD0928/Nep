package com.neusoft.nep.security;

import com.neusoft.nep.entity.NepmUser;
import com.neusoft.nep.mapper.NepmUserMapper;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;

@Service
public class NepmUserDetailsService implements UserDetailsService {

    @Resource
    private NepmUserMapper nepmUserMapper;

    @Override
    public UserDetails loadUserByUsername(String employeeCode) throws UsernameNotFoundException {
        NepmUser user = nepmUserMapper.selectByEmployeeCode(employeeCode);
        if (user == null || user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户不存在或已被禁用");
        }
        return new User(employeeCode, user.getPassword(),
            true, true, true, true, Collections.emptyList());
    }
}
