package com.zy.aiIntelligent.domain.user.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.entities.UserRole;
import com.zy.aiIntelligent.domain.user.enums.UserStatus;
import com.zy.aiIntelligent.domain.user.mapper.UserMapper;
import com.zy.aiIntelligent.domain.user.mapper.UserRoleMapper;
import com.zy.aiIntelligent.domain.user.vo.UserLoginCmd;
import com.zy.aiIntelligent.domain.user.vo.UserRegisterCmd;
import com.zy.aiIntelligent.domain.user.vo.UserVO;
import com.zy.aiIntelligent.infrastructure.sms.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * 用户服务
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final SmsService smsService;

    /**
     * 默认用户角色编码
     */
    private static final String DEFAULT_USER_ROLE = "ROLE_USER";

    /**
     * 用户注册
     *
     * @param cmd 注册命令
     * @return 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long register(UserRegisterCmd cmd) {
        log.info("用户注册，username: {}", cmd.getUsername());

        // 验证手机验证码
        if (!smsService.verifyCode(cmd.getPhone(), cmd.getCode())) {
            throw new IllegalArgumentException("验证码错误或已过期");
        }

        // 检查用户名是否已存在
        if (existsByUsername(cmd.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }

        // 检查手机号是否已存在
        if (existsByPhone(cmd.getPhone())) {
            throw new IllegalArgumentException("手机号已被注册");
        }

        // 验证密码和确认密码是否一致
        if (!cmd.getPassword().equals(cmd.getConfirmPassword())) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }

        // 创建用户
        User user = User.builder()
                .username(cmd.getUsername())
                .password(passwordEncoder.encode(cmd.getPassword()))
                .nickname(StringUtils.hasText(cmd.getNickname()) ? cmd.getNickname() : cmd.getUsername())
                .phone(cmd.getPhone())
                .status(UserStatus.NORMAL.getCode())
                .build();

        userMapper.insert(user);
        log.info("用户注册成功，userId: {}", user.getId());

        // 分配默认用户角色
        assignDefaultRole(user.getId());

        return user.getId();
    }

    /**
     * 为用户分配默认角色
     *
     * @param userId 用户ID
     */
    private void assignDefaultRole(Long userId) {
        roleService.getByRoleCode(DEFAULT_USER_ROLE).ifPresentOrElse(
                role -> {
                    UserRole userRole = UserRole.builder()
                            .userId(userId)
                            .roleId(role.getId())
                            .build();
                    userRoleMapper.insert(userRole);
                    log.info("为用户分配默认角色成功，userId: {}, roleCode: {}", userId, DEFAULT_USER_ROLE);
                },
                () -> log.warn("默认角色不存在，roleCode: {}", DEFAULT_USER_ROLE)
        );
    }

    /**
     * 用户登录
     *
     * @param cmd 登录命令
     * @return 用户信息
     */
    public User login(UserLoginCmd cmd) {
        log.info("用户登录，username: {}", cmd.getUsername());

        // 查询用户
        User user = getByUsername(cmd.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));

        // 验证密码
        if (!passwordEncoder.matches(cmd.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        // 检查用户状态
        if (!UserStatus.NORMAL.getCode().equals(user.getStatus())) {
            UserStatus status = UserStatus.fromCode(user.getStatus());
            throw new IllegalArgumentException("账户已被" + (status != null ? status.getDescription() : "禁用"));
        }

        log.info("用户登录成功，userId: {}", user.getId());
        return user;
    }

    /**
     * 根据ID查询用户
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    public User getById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return user;
    }

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    public Optional<User> getByUsername(String username) {
        return Optional.ofNullable(userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        ));
    }

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    public boolean existsByUsername(String username) {
        return userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        ) > 0;
    }

    /**
     * 检查邮箱是否存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    public boolean existsByEmail(String email) {
        return userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getEmail, email)
        ) > 0;
    }

    /**
     * 检查手机号是否存在
     *
     * @param phone 手机号
     * @return 是否存在
     */
    public boolean existsByPhone(String phone) {
        return userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
        ) > 0;
    }

    /**
     * 更新用户最后登录信息
     *
     * @param userId 用户ID
     * @param ip     登录IP
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateLastLoginInfo(Long userId, String ip) {
        User user = getById(userId);
        user.setLastLoginAt(java.time.LocalDateTime.now());
        user.setLastLoginIp(ip);
        userMapper.updateById(user);
    }

    /**
     * 分页查询用户
     *
     * @param page     页码
     * @param size     每页大小
     * @param keyword  搜索关键词
     * @return 用户分页数据
     */
    public IPage<User> page(int page, int size, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword)
                    .or().like(User::getPhone, keyword);
        }
        return userMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 查询所有用户
     *
     * @return 用户列表
     */
    public List<User> listAll() {
        return userMapper.selectList(null);
    }

    /**
     * 更新用户状态
     *
     * @param userId 用户ID
     * @param status 状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long userId, Integer status) {
        User user = getById(userId);
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("更新用户状态成功，userId: {}, status: {}", userId, status);
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        userMapper.deleteById(userId);

        // 删除用户角色关联
        userRoleMapper.delete(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );
        log.info("删除用户成功，userId: {}", userId);
    }
}
