package com.zy.aiIntelligent.domain.user.services;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.entities.UserRole;
import com.zy.aiIntelligent.domain.user.enums.UserStatus;
import com.zy.aiIntelligent.domain.user.mapper.UserMapper;
import com.zy.aiIntelligent.domain.user.mapper.UserRoleMapper;
import com.zy.aiIntelligent.domain.user.vo.AdminLoginCmd;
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
        String loginType = StringUtils.hasText(cmd.getLoginType()) ? cmd.getLoginType().toUpperCase() : "PASSWORD";
        log.info("用户登录，phone: {}, loginType: {}", cmd.getPhone(), loginType);

        // 按手机号查询用户
        User user = getByPhone(cmd.getPhone())
                .orElseThrow(() -> new IllegalArgumentException("手机号未注册，请检查后重试"));

        if ("SMS".equals(loginType)) {
            // 短信验证码登录：验证验证码
            if (!StringUtils.hasText(cmd.getCode())) {
                throw new IllegalArgumentException("验证码不能为空");
            }
            if (!smsService.verifyCode(cmd.getPhone(), cmd.getCode())) {
                throw new IllegalArgumentException("验证码错误或已过期");
            }
        } else {
            // 密码登录：验证密码
            if (!StringUtils.hasText(cmd.getPassword())) {
                throw new IllegalArgumentException("密码不能为空");
            }
            if (!passwordEncoder.matches(cmd.getPassword(), user.getPassword())) {
                throw new IllegalArgumentException("密码错误，请检查后重试");
            }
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
     * 管理员登录（按用户名 + 密码）
     */
    public User adminLogin(AdminLoginCmd cmd) {
        log.info("管理员登录，username: {}", cmd.getUsername());

        User user = getByUsername(cmd.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));

        if (!passwordEncoder.matches(cmd.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        if (!UserStatus.NORMAL.getCode().equals(user.getStatus())) {
            UserStatus status = UserStatus.fromCode(user.getStatus());
            throw new IllegalArgumentException("账户已被" + (status != null ? status.getDescription() : "禁用"));
        }

        log.info("管理员登录成功，userId: {}", user.getId());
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
     * 根据手机号查询用户
     *
     * @param phone 手机号
     * @return 用户信息
     */
    public Optional<User> getByPhone(String phone) {
        return Optional.ofNullable(userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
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
    public IPage<User> page(int page, int size, String keyword, Long roleId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword)
                    .or().like(User::getPhone, keyword));
        }
        // 按角色筛选
        if (roleId != null && roleId > 0) {
            wrapper.inSql(User::getId, "SELECT user_id FROM user_role WHERE role_id = " + roleId);
        }
        // MyBatis Plus的Page是从第1页开始，前端传入的是从0开始，需要+1
        return userMapper.selectPage(new Page<>(page + 1, size), wrapper);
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

    /**
     * 更新用户资料
     *
     * @param userId   用户ID
     * @param nickname 昵称
     * @param email    邮箱
     * @param realName 真实姓名
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(Long userId, String nickname, String email, String realName) {
        User user = getById(userId);

        if (StringUtils.hasText(nickname)) {
            user.setNickname(nickname);
        }

        if (StringUtils.hasText(email)) {
            // 检查邮箱是否被其他用户使用
            Long emailCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getEmail, email)
                            .ne(User::getId, userId)
            );
            if (emailCount > 0) {
                throw new IllegalArgumentException("该邮箱已被其他用户使用");
            }
            user.setEmail(email);
        }

        if (StringUtils.hasText(realName)) {
            user.setRealName(realName);
        }

        userMapper.updateById(user);
        log.info("更新用户资料成功，userId: {}", userId);
    }

    /**
     * 更新用户头像
     *
     * @param userId 用户ID
     * @param avatar 头像文件ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAvatar(Long userId, Long avatar) {
        if (avatar == null) {
            throw new IllegalArgumentException("头像文件ID不能为空");
        }

        User user = getById(userId);
        user.setAvatar(avatar);
        userMapper.updateById(user);
        log.info("更新用户头像成功，userId: {}", userId);
    }

    /**
     * 修改密码
     *
     * @param userId      用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new IllegalArgumentException("密码不能为空");
        }

        if (oldPassword.equals(newPassword)) {
            throw new IllegalArgumentException("新密码不能与旧密码相同");
        }

        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("新密码长度不能少于6位");
        }

        User user = getById(userId);

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("旧密码错误");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        log.info("修改密码成功，userId: {}", userId);
    }

    /**
     * 管理员创建用户
     *
     * @param cmd 创建用户命令
     * @return 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createUserByAdmin(com.zy.aiIntelligent.domain.user.vo.AdminCreateUserCmd cmd) {
        log.info("管理员创建用户，username: {}", cmd.getUsername());

        // 检查用户名是否已存在
        if (existsByUsername(cmd.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }

        // 检查手机号是否已存在
        if (StringUtils.hasText(cmd.getPhone()) && existsByPhone(cmd.getPhone())) {
            throw new IllegalArgumentException("手机号已被注册");
        }

        // 检查邮箱是否已存在
        if (StringUtils.hasText(cmd.getEmail()) && existsByEmail(cmd.getEmail())) {
            throw new IllegalArgumentException("邮箱已被注册");
        }

        // 创建用户
        User user = User.builder()
                .username(cmd.getUsername())
                .password(passwordEncoder.encode(cmd.getPassword()))
                .nickname(StringUtils.hasText(cmd.getNickname()) ? cmd.getNickname() : cmd.getUsername())
                .realName(cmd.getRealName())
                .phone(cmd.getPhone())
                .email(cmd.getEmail())
                .status(UserStatus.NORMAL.getCode())
                .build();

        userMapper.insert(user);
        log.info("管理员创建用户成功，userId: {}", user.getId());

        // 分配角色
        if (cmd.getRoleIds() != null && !cmd.getRoleIds().isEmpty()) {
            assignRoles(user.getId(), cmd.getRoleIds());
        } else {
            // 分配默认用户角色
            assignDefaultRole(user.getId());
        }

        return user.getId();
    }

    /**
     * 管理员更新用户信息
     *
     * @param userId 用户ID
     * @param cmd    更新命令
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserByAdmin(Long userId, com.zy.aiIntelligent.domain.user.vo.AdminUpdateUserCmd cmd) {
        log.info("管理员更新用户信息，userId: {}", userId);

        User user = getById(userId);

        if (StringUtils.hasText(cmd.getNickname())) {
            user.setNickname(cmd.getNickname());
        }

        if (StringUtils.hasText(cmd.getRealName())) {
            user.setRealName(cmd.getRealName());
        }

        if (StringUtils.hasText(cmd.getEmail())) {
            // 检查邮箱是否被其他用户使用
            Long emailCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getEmail, cmd.getEmail())
                            .ne(User::getId, userId)
            );
            if (emailCount > 0) {
                throw new IllegalArgumentException("该邮箱已被其他用户使用");
            }
            user.setEmail(cmd.getEmail());
        }

        if (StringUtils.hasText(cmd.getPhone())) {
            // 检查手机号是否被其他用户使用
            Long phoneCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getPhone, cmd.getPhone())
                            .ne(User::getId, userId)
            );
            if (phoneCount > 0) {
                throw new IllegalArgumentException("该手机号已被其他用户使用");
            }
            user.setPhone(cmd.getPhone());
        }

        if (cmd.getDeptId() != null) {
            user.setDeptId(cmd.getDeptId());
        }

        userMapper.updateById(user);
        log.info("管理员更新用户信息成功，userId: {}", userId);
    }

    /**
     * 为用户分配角色（覆盖原有角色）
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, java.util.List<Long> roleIds) {
        log.info("为用户分配角色，userId: {}, roleIds: {}", userId, roleIds);

        // 删除原有角色
        userRoleMapper.delete(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );

        // 分配新角色
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                // 验证角色是否存在
                if (roleService.getById(roleId) == null) {
                    throw new IllegalArgumentException("角色不存在，roleId: " + roleId);
                }

                UserRole userRole = UserRole.builder()
                        .userId(userId)
                        .roleId(roleId)
                        .build();
                userRoleMapper.insert(userRole);
            }
        }

        log.info("为用户分配角色成功，userId: {}", userId);
    }

    /**
     * 获取用户的角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    public java.util.List<com.zy.aiIntelligent.domain.user.entities.Role> getUserRoles(Long userId) {
        // 查询用户角色关联
        java.util.List<UserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId)
        );

        if (userRoles.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 查询角色详情
        java.util.List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .toList();

        return roleService.listAll().stream()
                .filter(role -> roleIds.contains(role.getId()))
                .toList();
    }

    /**
     * 重置用户密码
     *
     * @param userId 用户ID
     * @return 新密码
     */
    @Transactional(rollbackFor = Exception.class)
    public String resetPassword(Long userId) {
        log.info("重置用户密码，userId: {}", userId);

        User user = getById(userId);

        // 生成随机密码
        String newPassword = org.apache.commons.lang3.RandomStringUtils.randomAlphanumeric(8);
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);

        log.info("重置用户密码成功，userId: {}", userId);
        return newPassword;
    }
}
