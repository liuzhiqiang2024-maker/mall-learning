package com.example.malldemo.service.impl;
import com.example.malldemo.auth.JwtUtil;
import com.example.malldemo.dto.LoginDTO;
import com.example.malldemo.dto.LoginVO;
import com.example.malldemo.entity.LoginFail;
import com.example.malldemo.entity.User;
import com.example.malldemo.exception.BusinessException;
import com.example.malldemo.mapper.LoginFailMapper;
import com.example.malldemo.mapper.UserMapper;
import com.example.malldemo.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl  implements AuthService {
    /** 连续失败几次后锁定 */
    private static final int MAX_FAIL = 5;
    /** 锁定时长（分钟） */
    private static final int LOCK_MINUTES = 15;
    /** 锁定提示。文案里的分钟数要和 LOCK_MINUTES 保持一致 */
    private static final String LOCK_MESSAGE = "尝试次数过多，请 15 分钟后再试";
    /** 账号不存在时用来陪跑 BCrypt 的假哈希，目的是让两条分支耗时接近。
     *  它对应什么密码无所谓，因为我们不采用校验结果。cost 必须和真实密码一致（$2a$10$）。 */
    private static final String DUMMY_HASH =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private LoginFailMapper loginFailMapper;

    @Override
    public LoginVO login(LoginDTO dto) {
        String username = dto.getUsername();

        // ① 先看锁。锁没到期就直接拒绝，不校验密码，也不做 BCrypt 运算。
        LoginFail record = loginFailMapper.findByUsername(username);
        if (record != null && record.getLockUntil() != null) {
            if (record.getLockUntil().isAfter(LocalDateTime.now())) {
                throw new BusinessException(401, LOCK_MESSAGE);
            }
            // ② 锁已过期：清零，按"从未失败"重新开始
            loginFailMapper.clear(username);
        }

        // ③ 校验账号和密码
        User user = userMapper.findByUsername(username);

        // 账号不存在时用假哈希顶替，让两次 BCrypt 的耗时接近，避免靠响应时间判断账号是否存在。
        String hash = (user != null) ? user.getPassword() : DUMMY_HASH;
        boolean passwordOk = passwordEncoder.matches(dto.getPassword(), hash);

        if (user == null || !passwordOk) {
            // 失败就计数。账号不存在也照样计数，这样两种失败留下的痕迹一模一样。
            loginFailMapper.increaseFailCount(username);
            loginFailMapper.lockIfReached(username, MAX_FAIL, LOCK_MINUTES);
            throw new BusinessException(401, "用户名或密码错误");
        }


        // ④ 登录成功：清零，下次从 0 开始数
        loginFailMapper.clear(username);

        String token = jwtUtil.issue(user.getId(), user.getUsername(),user.getRole());
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setToken(token);
        return vo;
    }
}

