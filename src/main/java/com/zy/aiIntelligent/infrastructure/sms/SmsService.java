package com.zy.aiIntelligent.infrastructure.sms;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 短信验证码服务（使用Redis模拟）
 *
 * @author AI Assistant
 * @since 2026-02-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmsService {

    private final StringRedisTemplate redisTemplate;

    private static final String CODE_PREFIX = "sms:code:";
    private static final int CODE_LENGTH = 6;
    private static final int CODE_EXPIRE_MINUTES = 5;

    /**
     * 发送验证码
     *
     * @param phone 手机号
     * @return 验证码key
     */
    public String sendCode(String phone) {
        log.info("发送验证码，phone: {}", phone);

        // 生成6位随机验证码
        String code = generateCode();

        // 生成验证码key
        String codeKey = CODE_PREFIX + phone;

        // 存储到Redis，5分钟过期
        redisTemplate.opsForValue().set(codeKey, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        // 实际项目中这里应该调用短信服务商API发送验证码
        // 这里打印到控制台用于测试
        log.info("====== 验证码发送成功 ======");
        log.info("手机号: {}", phone);
        log.info("验证码: {}", code);
        log.info("有效期: {} 分钟", CODE_EXPIRE_MINUTES);
        log.info("==========================");

        return codeKey;
    }

    /**
     * 验证验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 是否验证成功
     */
    public boolean verifyCode(String phone, String code) {
        String codeKey = CODE_PREFIX + phone;
        String storedCode = redisTemplate.opsForValue().get(codeKey);

        if (storedCode == null) {
            log.warn("验证码不存在或已过期，phone: {}", phone);
            return false;
        }

        boolean isValid = storedCode.equals(code);
        if (isValid) {
            // 验证成功后删除验证码
            redisTemplate.delete(codeKey);
            log.info("验证码验证成功，phone: {}", phone);
        } else {
            log.warn("验证码验证失败，phone: {}, 输入: {}, 存储: {}", phone, code, storedCode);
        }

        return isValid;
    }

    /**
     * 生成随机验证码
     *
     * @return 验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 检查验证码是否存在
     *
     * @param phone 手机号
     * @return 是否存在
     */
    public boolean hasCode(String phone) {
        String codeKey = CODE_PREFIX + phone;
        return Boolean.TRUE.equals(redisTemplate.hasKey(codeKey));
    }
}
