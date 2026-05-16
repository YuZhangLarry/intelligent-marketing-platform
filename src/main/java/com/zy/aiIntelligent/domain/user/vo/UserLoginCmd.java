package com.zy.aiIntelligent.domain.user.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录命令
 *
 * @author AI Assistant
 * @since 2026-01-30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginCmd {

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /**
     * 密码（PASSWORD模式必填）
     */
    private String password;

    /**
     * 用户名（可选，兼容旧版密码登录场景）
     */
    private String username;

    /**
     * 登录方式：PASSWORD / SMS，默认PASSWORD
     */
    private String loginType;

    /**
     * 短信验证码（SMS模式必填）
     */
    private String code;
}
