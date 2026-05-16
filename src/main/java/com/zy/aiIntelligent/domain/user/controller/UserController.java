package com.zy.aiIntelligent.domain.user.controller;

import com.zy.aiIntelligent.domain.auth.service.TokenService;
import com.zy.aiIntelligent.domain.user.entities.User;
import com.zy.aiIntelligent.domain.user.services.UserService;
import com.zy.aiIntelligent.domain.user.vo.UserVO;
import com.zy.aiIntelligent.infrastructure.file.FileManageService;
import com.zy.aiIntelligent.infrastructure.file.entities.FileInfo;
import com.zy.aiIntelligent.shared.result.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 用户信息控制器
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final TokenService tokenService;
    private final FileManageService fileManageService;

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/current")
    public Result<UserVO> getCurrentUser() {
        Long userId = tokenService.getUserId();
        User user = userService.getById(userId);
        return Result.success(convertToVO(user));
    }

    /**
     * 更新用户资料
     *
     * @param cmd 更新资料命令
     * @return 成功响应
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileCmd cmd) {
        Long userId = tokenService.getUserId();
        userService.updateProfile(userId, cmd.getNickname(), cmd.getEmail(), cmd.getRealName());
        return Result.success();
    }

    /**
     * 更新用户头像
     *
     * @param cmd 头像命令
     * @return 成功响应
     */
    @PutMapping("/avatar")
    public Result<Void> updateAvatar(@Valid @RequestBody UpdateAvatarCmd cmd) {
        Long userId = tokenService.getUserId();
        userService.updateAvatar(userId, cmd.getAvatar());
        return Result.success();
    }

    /**
     * 上传头像（支持MD5去重）
     *
     * @param file 头像文件
     * @return 头像URL
     */
    @PostMapping("/avatar/upload")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            Long userId = tokenService.getUserId();

            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.startsWith("image/"))) {
                return Result.error("只支持图片文件");
            }

            // 验证文件大小（最大10MB）
            long maxSize = 10 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                return Result.error("图片大小不能超过10MB");
            }

            // 使用FileManageService上传（支持MD5去重）
            FileInfo fileInfo = fileManageService.uploadWithDeduplication(file, "avatar", userId);

            // 更新用户头像（存储文件ID）
            userService.updateAvatar(userId, fileInfo.getId());

            log.info("用户上传头像成功，userId: {}, fileId: {}, url: {}", userId, fileInfo.getId(), fileInfo.getFileUrl());
            return Result.success(fileInfo.getFileUrl());

        } catch (IOException e) {
            log.error("上传头像失败", e);
            return Result.error("上传头像失败: " + e.getMessage());
        }
    }

    /**
     * 修改密码
     *
     * @param cmd 修改密码命令
     * @return 成功响应
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordCmd cmd) {
        Long userId = tokenService.getUserId();
        userService.changePassword(userId, cmd.getOldPassword(), cmd.getNewPassword());
        return Result.success();
    }

    /**
     * 转换为VO
     *
     * @param user 用户实体
     * @return 用户VO
     */
    private UserVO convertToVO(User user) {
        UserVO.UserVOBuilder builder = UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .realName(user.getRealName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .deptId(user.getDeptId())
                .lastLoginAt(user.getLastLoginAt())
                .lastLoginIp(user.getLastLoginIp());

        // 如果用户有头像，查询文件信息并设置 avatarUrl
        if (user.getAvatar() != null) {
            try {
                com.zy.aiIntelligent.infrastructure.file.entities.FileInfo fileInfo =
                        fileManageService.getById(user.getAvatar());
                if (fileInfo != null) {
                    builder.avatarUrl(fileInfo.getFileUrl());
                }
            } catch (Exception e) {
                // 忽略异常，avatarUrl 保持为 null
                log.warn("获取用户头像URL失败，userId: {}, avatarId: {}", user.getId(), user.getAvatar(), e);
            }
        }

        return builder.build();
    }

    /**
     * 更新资料命令
     */
    @Data
    public static class UpdateProfileCmd {
        /**
         * 昵称
         */
        private String nickname;

        /**
         * 邮箱
         */
        private String email;

        /**
         * 真实姓名
         */
        private String realName;
    }

    /**
     * 更新头像命令
     */
    @Data
    public static class UpdateAvatarCmd {
        /**
         * 头像文件ID
         */
        @NotNull(message = "头像文件ID不能为空")
        private Long avatar;
    }

    /**
     * 修改密码命令
     */
    @Data
    public static class ChangePasswordCmd {
        /**
         * 旧密码
         */
        @NotBlank(message = "旧密码不能为空")
        private String oldPassword;

        /**
         * 新密码
         */
        @NotBlank(message = "新密码不能为空")
        private String newPassword;
    }
}
