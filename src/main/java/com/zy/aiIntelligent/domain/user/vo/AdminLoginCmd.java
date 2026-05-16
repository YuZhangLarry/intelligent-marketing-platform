package com.zy.aiIntelligent.domain.user.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理员登录命令
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginCmd {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
