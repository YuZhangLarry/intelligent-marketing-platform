package com.zy.aiIntelligent.domain.ai.orchestration;

import lombok.Getter;

/**
 * 评估节点结果
 * 用于需要对输出进行评分和反馈的场景
 *
 * @author AI Assistant
 * @since 2026-03-25
 */
@Getter
public class EvaluationResult {

    /**
     * 评分（0-100）
     */
    private final Integer score;

    /**
     * 反馈意见
     */
    private final String feedback;

    /**
     * 改进建议列表
     */
    private final java.util.List<String> improvementSuggestions;

    /**
     * 是否通过
     */
    private final boolean passed;

    /**
     * 额外数据
     */
    private final java.util.Map<String, Object> extraData;

    private EvaluationResult(Integer score, String feedback, java.util.List<String> improvementSuggestions,
                            boolean passed, java.util.Map<String, Object> extraData) {
        this.score = score;
        this.feedback = feedback;
        this.improvementSuggestions = improvementSuggestions != null ? improvementSuggestions : new java.util.ArrayList<>();
        this.passed = passed;
        this.extraData = extraData != null ? extraData : new java.util.HashMap<>();
    }

    /**
     * 创建通过的结果
     */
    public static EvaluationResult pass(Integer score, String feedback) {
        return new EvaluationResult(score, feedback, new java.util.ArrayList<>(), true, null);
    }

    /**
     * 创建通过的结果（带改进建议）
     */
    public static EvaluationResult pass(Integer score, String feedback, java.util.List<String> suggestions) {
        return new EvaluationResult(score, feedback, suggestions, true, null);
    }

    /**
     * 创建不通过的结果
     */
    public static EvaluationResult fail(Integer score, String feedback, java.util.List<String> suggestions) {
        return new EvaluationResult(score, feedback, suggestions, false, null);
    }

    /**
     * 创建不通过的结果（带额外数据）
     */
    public static EvaluationResult fail(Integer score, String feedback, java.util.List<String> suggestions,
                                       java.util.Map<String, Object> extraData) {
        return new EvaluationResult(score, feedback, suggestions, false, extraData);
    }

    /**
     * 添加额外数据
     */
    public EvaluationResult addExtraData(String key, Object value) {
        this.extraData.put(key, value);
        return this;
    }

    /**
     * 获取改进建议的文本形式
     */
    public String getImprovementSuggestionsText() {
        if (improvementSuggestions.isEmpty()) {
            return "";
        }
        return String.join("; ", improvementSuggestions);
    }
}
