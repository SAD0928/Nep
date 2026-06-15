package com.neusoft.nep.service;

import com.github.pagehelper.PageHelper;
import com.neusoft.nep.common.PageResult;
import com.neusoft.nep.entity.NepsUser;
import com.neusoft.nep.entity.SupervisionReport;
import com.neusoft.nep.mapper.NepsUserMapper;
import com.neusoft.nep.mapper.SupervisionReportMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NepsService {

    @Resource
    private NepsUserMapper nepsUserMapper;
    @Resource
    private SupervisionReportMapper reportMapper;
    @Resource
    private PasswordEncoder passwordEncoder;

    public NepsUser register(NepsUser user) {
        NepsUser exist = nepsUserMapper.selectByPhone(user.getPhone());
        if (exist != null) {
            throw new RuntimeException("该手机号已注册");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        nepsUserMapper.insert(user);
        return user;
    }

    public NepsUser login(String phone, String password) {
        NepsUser user = nepsUserMapper.selectByPhone(phone);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("手机号或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        return user;
    }

    public void submitReport(SupervisionReport report) {
        report.setStatus(0);
        report.setCreateTime(LocalDateTime.now());
        reportMapper.insert(report);
    }

    public PageResult<SupervisionReport> getMyReports(Integer userId, int page, int size, Integer level) {
        PageHelper.startPage(page, size);
        List<SupervisionReport> list = reportMapper.selectByCondition(userId, null, level, null);
        return PageResult.of(list);
    }

    public SupervisionReport getReportDetail(Integer reportId) {
        return reportMapper.selectById(reportId);
    }

    public void resetPassword(Integer userId, String newPassword) {
        NepsUser user = nepsUserMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setPassword(passwordEncoder.encode(newPassword));
        nepsUserMapper.updateById(user);
    }

    public void resetPasswordByPhone(String phone, String newPassword) {
        NepsUser user = nepsUserMapper.selectByPhone(phone);
        if (user == null) throw new RuntimeException("该手机号未注册");
        user.setPassword(passwordEncoder.encode(newPassword));
        nepsUserMapper.updateById(user);
    }
}
