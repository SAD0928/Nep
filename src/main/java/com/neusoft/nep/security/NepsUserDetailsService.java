package com.neusoft.nep.security;

import com.neusoft.nep.entity.NepsUser;
import com.neusoft.nep.mapper.NepsUserMapper;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;

@Service
public class NepsUserDetailsService implements UserDetailsService {

    @Resource
    private NepsUserMapper nepsUserMapper;

    @Override
    public UserDetails loadUserByUsername(String phone) throws UsernameNotFoundException {
        NepsUser user = nepsUserMapper.selectByPhone(phone);
        if (user == null || user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户不存在或已被禁用");
        }
        return new User(phone, user.getPassword(),
            true, true, true, true, Collections.emptyList());
    }
}
