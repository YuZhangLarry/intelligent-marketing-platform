package com.zy.aiIntelligent.infrastructure.log.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 敏感信息脱敏工具
 */
@Slf4j
@Component
public class SensitiveUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    // 敏感字段名正则匹配模式
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("password|pwd|pass", Pattern.CASE_INSENSITIVE);
    private static final Pattern TOKEN_PATTERN = Pattern.compile("token|access_token|refresh_token|authorization", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE_PATTERN = Pattern.compile("phone|mobile|tel", Pattern.CASE_INSENSITIVE);
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("id_card|idcard|identity", Pattern.CASE_INSENSITIVE);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("email|mail", Pattern.CASE_INSENSITIVE);

    /**
     * 对JSON字符串进行脱敏处理
     */
    public String desensitize(String jsonStr) {
        if (jsonStr == null || jsonStr.isEmpty()) {
            return jsonStr;
        }

        try {
            JsonNode rootNode = OBJECT_MAPPER.readTree(jsonStr);
            desensitizeNode(rootNode);
            return OBJECT_MAPPER.writeValueAsString(rootNode);
        } catch (JsonProcessingException e) {
            // JSON解析失败，返回原字符串
            return jsonStr;
        }
    }

    /**
     * 对对象进行脱敏处理
     */
    public String desensitize(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            String jsonStr = OBJECT_MAPPER.writeValueAsString(obj);
            return desensitize(jsonStr);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }

    /**
     * 递归脱敏JSON节点
     */
    private void desensitizeNode(JsonNode node) {
        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();

            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                String fieldName = field.getKey();
                JsonNode valueNode = field.getValue();

                if (valueNode.isValueNode() && valueNode.isTextual()) {
                    String value = valueNode.asText();
                    String maskedValue = maskField(fieldName, value);
                    if (!value.equals(maskedValue)) {
                        objectNode.put(fieldName, maskedValue);
                    }
                } else if (!valueNode.isValueNode()) {
                    desensitizeNode(valueNode);
                }
            }
        } else if (node.isArray()) {
            for (JsonNode arrayItem : node) {
                desensitizeNode(arrayItem);
            }
        }
    }

    /**
     * 根据字段名对值进行脱敏
     */
    private String maskField(String fieldName, String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        // 密码类：全部脱敏
        if (PASSWORD_PATTERN.matcher(fieldName).matches()) {
            return "******";
        }

        // Token类：全部脱敏
        if (TOKEN_PATTERN.matcher(fieldName).matches()) {
            return "******";
        }

        // 手机号：保留前3后4位
        if (PHONE_PATTERN.matcher(fieldName).matches()) {
            return maskPhone(value);
        }

        // 身份证：保留前6后4位
        if (ID_CARD_PATTERN.matcher(fieldName).matches()) {
            return maskIdCard(value);
        }

        // 邮箱：保留前2位+@域
        if (EMAIL_PATTERN.matcher(fieldName).matches()) {
            return maskEmail(value);
        }

        return value;
    }

    /**
     * 手机号脱敏：保留前3后4位
     */
    private String maskPhone(String phone) {
        if (phone.length() >= 7) {
            return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
        }
        return "****";
    }

    /**
     * 身份证脱敏：保留前6后4位
     */
    private String maskIdCard(String idCard) {
        if (idCard.length() >= 10) {
            return idCard.substring(0, 6) + "****" + idCard.substring(idCard.length() - 4);
        }
        return "****";
    }

    /**
     * 邮箱脱敏：保留前2位+@域
     */
    private String maskEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex > 2) {
            String prefix = email.substring(0, 2);
            String domain = email.substring(atIndex);
            return prefix + "***" + domain;
        }
        return email;
    }
}
