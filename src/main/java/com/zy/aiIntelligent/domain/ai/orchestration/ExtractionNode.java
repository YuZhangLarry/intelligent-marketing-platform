package com.zy.aiIntelligent.domain.ai.orchestration;

import com.alibaba.cloud.ai.graph.OverAllState;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 信息提取节点基类
 * 提供从用户输入中提取结构化信息的能力
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Slf4j
public abstract class ExtractionNode<T> extends AbstractNode<NodeContext> {

    /**
     * 获取提取字段的定义
     */
    protected abstract List<FieldDefinition> getFieldDefinitions();

    /**
     * 构建提取提示词
     */
    protected abstract String buildExtractionPrompt(NodeContext context);

    /**
     * 解析提取结果
     */
    protected abstract Map<String, Object> parseExtractionResult(String response, NodeContext context);

    /**
     * 验证提取结果
     */
    protected ValidationResult validateExtraction(Map<String, Object> extractedData, NodeContext context) {
        return ValidationResult.success();
    }

    @Override
    protected final NodeResult execute(NodeContext context) throws Exception {
        // 检查输入
        String input = context.getString("input");
        if (input == null || input.trim().length() < 2) {
            return handleEmptyInput(context);
        }

        // 构建提示词
        String prompt = buildExtractionPrompt(context);

        // 调用LLM进行提取
        String response = callLLMForExtraction(prompt, context);

        log.info("[{}] 提取结果: {}", getNodeName(), response);

        // 解析结果
        Map<String, Object> extractedData = parseExtractionResult(response, context);

        // 验证结果
        ValidationResult validation = validateExtraction(extractedData, context);

        if (!validation.isValid()) {
            return handleValidationFailure(extractedData, validation, context);
        }

        // 成功
        Map<String, Object> resultData = new HashMap<>(extractedData);
        resultData.put("validation_passed", true);
        resultData.put("flow_status", "proceed");

        return NodeResult.success(resultData);
    }

    @Override
    protected final NodeContext createContext(OverAllState state) {
        return new NodeContext(state);
    }

    /**
     * 处理空输入
     */
    protected NodeResult handleEmptyInput(NodeContext context) {
        List<String> requiredFields = new ArrayList<>();
        for (FieldDefinition field : getFieldDefinitions()) {
            if (field.isRequired()) {
                requiredFields.add(field.getName());
            }
        }
        Map<String, Object> emptyInfo = new HashMap<>();
        return NodeResult.needMoreInfo("请提供相关信息 " + buildPromptForFields(requiredFields), emptyInfo);
    }

    /**
     * 处理验证失败
     */
    protected NodeResult handleValidationFailure(Map<String, Object> extractedData, ValidationResult validation,
                                                NodeContext context) {
        String promptMessage = validation.getMessage();
        if (promptMessage == null || promptMessage.isEmpty()) {
            promptMessage = buildPromptForFields(validation.getMissingFields());
        }

        Map<String, Object> data = new HashMap<>(extractedData);
        data.put("validation_passed", false);
        data.put("missing_fields", validation.getMissingFields());

        return NodeResult.needMoreInfo(promptMessage, data);
    }

    /**
     * 构建提示信息
     */
    protected String buildPromptForFields(List<String> fields) {
        if (fields.isEmpty()) {
            return "请提供更多详细信息";
        }
        StringBuilder sb = new StringBuilder("请提供以下信息：\n");
        for (String field : fields) {
            FieldDefinition def = findFieldDefinition(field);
            if (def != null) {
                sb.append("- ").append(def.getDisplayName()).append(def.getExample()).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * 查找字段定义
     */
    protected FieldDefinition findFieldDefinition(String fieldName) {
        return getFieldDefinitions().stream()
                .filter(f -> f.getName().equals(fieldName))
                .findFirst()
                .orElse(null);
    }

    /**
     * 调用LLM进行提取
     */
    protected String callLLMForExtraction(String prompt, NodeContext context) {
        // 默认使用简单的chatModel调用
        // 子类可以覆盖以使用更复杂的方式
        return chatModel.call(prompt);
    }

    /**
     * 字段定义
     */
    @lombok.Builder
    @lombok.Data
    public static class FieldDefinition {
        private String name;
        private String displayName;
        private String example;
        private boolean required;
        private Object defaultValue;

        public FieldDefinition(String name, String displayName, String example, boolean required, Object defaultValue) {
            this.name = name;
            this.displayName = displayName;
            this.example = example;
            this.required = required;
            this.defaultValue = defaultValue;
        }
    }

    /**
     * 验证结果
     */
    @lombok.Getter
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        private final List<String> missingFields;

        private ValidationResult(boolean valid, String message, List<String> missingFields) {
            this.valid = valid;
            this.message = message;
            this.missingFields = missingFields != null ? missingFields : new ArrayList<>();
        }

        public static ValidationResult success() {
            return new ValidationResult(true, null, new ArrayList<>());
        }

        public static ValidationResult fail(String message, List<String> missingFields) {
            return new ValidationResult(false, message, missingFields);
        }

        public static ValidationResult fail(String message) {
            return new ValidationResult(false, message, new ArrayList<>());
        }
    }
}
