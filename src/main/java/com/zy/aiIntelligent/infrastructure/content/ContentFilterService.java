package com.zy.aiIntelligent.infrastructure.content;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 内容过滤服务（基于 DFA 算法实现违禁词检测）
 *
 * @author AI Assistant
 * @since 2026-05-13
 */
@Slf4j
@Service
public class ContentFilterService {

    /**
     * DFA 敏感词树根节点
     * Key: 首字符, Value: 子节点 Map
     */
    private final Map<Character, Map> sensitiveWordMap = new HashMap<>();

    /**
     * 敏感词文件路径
     */
    private static final String SENSITIVE_WORDS_FILE = "sensitive-words.txt";

    /**
     * 初始化：加载敏感词库并构建 DFA 树
     */
    @PostConstruct
    public void init() {
        Set<String> words = loadSensitiveWords();
        buildDfaTree(words);
        log.info("敏感词库加载完成，共 {} 个词条，DFA 节点数: {}",
                words.size(), countDfaNodes(sensitiveWordMap));
    }

    /**
     * 检查文本是否包含敏感词
     *
     * @param text 待检查文本
     * @return 是否包含敏感词
     */
    public boolean containsSensitiveWords(String text) {
        return !findSensitiveWords(text).isEmpty();
    }

    /**
     * 查找文本中包含的敏感词
     *
     * @param text 待检查文本
     * @return 匹配到的敏感词列表（去重）
     */
    public List<String> findSensitiveWords(String text) {
        List<String> result = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return result;
        }

        int length = text.length();
        for (int i = 0; i < length; i++) {
            int matchLength = checkSensitiveWord(text, i);
            if (matchLength > 0) {
                String matched = text.substring(i, i + matchLength);
                result.add(matched);
                // 跳过已匹配的部分
                i += matchLength - 1;
            }
        }

        return result;
    }

    /**
     * 检查并过滤文本中的敏感词，替换为 *
     *
     * @param text 原始文本
     * @return 过滤后的文本（敏感词被替换为 ***）
     */
    public String filter(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        StringBuilder filtered = new StringBuilder();
        int length = text.length();
        int i = 0;
        while (i < length) {
            int matchLength = checkSensitiveWord(text, i);
            if (matchLength > 0) {
                filtered.append("***");
                i += matchLength;
            } else {
                filtered.append(text.charAt(i));
                i++;
            }
        }

        return filtered.toString();
    }

    /**
     * 检查从指定位置开始的文本是否匹配敏感词
     * DFA 匹配算法
     *
     * @param text      文本
     * @param beginIndex 起始位置
     * @return 匹配到的敏感词长度，0 表示未匹配
     */
    private int checkSensitiveWord(String text, int beginIndex) {
        int matchLength = 0;
        Map currentMap = sensitiveWordMap;

        for (int i = beginIndex; i < text.length(); i++) {
            char c = text.charAt(i);
            Map nextMap = (Map) currentMap.get(c);
            if (nextMap == null) {
                break;
            }
            matchLength++;
            // 判断是否为敏感词结尾（"isEnd"=1 标记）
            if ("1".equals(nextMap.get("isEnd"))) {
                return matchLength;
            }
            currentMap = nextMap;
        }

        return 0;
    }

    /**
     * 构建 DFA 树
     */
    @SuppressWarnings("unchecked")
    private void buildDfaTree(Set<String> words) {
        sensitiveWordMap.clear();

        for (String word : words) {
            if (word == null || word.isEmpty()) {
                continue;
            }

            Map currentMap = sensitiveWordMap;
            for (int i = 0; i < word.length(); i++) {
                char c = word.charAt(i);
                Map nextMap = (Map) currentMap.get(c);
                if (nextMap == null) {
                    nextMap = new HashMap();
                    currentMap.put(c, nextMap);
                }
                currentMap = nextMap;

                // 最后一个字符，标记结束
                if (i == word.length() - 1) {
                    currentMap.put("isEnd", "1");
                }
            }
        }
    }

    /**
     * 加载敏感词文件
     */
    private Set<String> loadSensitiveWords() {
        Set<String> words = new LinkedHashSet<>();

        try {
            ClassPathResource resource = new ClassPathResource(SENSITIVE_WORDS_FILE);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim().toLowerCase();
                    // 跳过空行和注释行
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    words.add(line);
                }
            }
        } catch (Exception e) {
            log.error("加载敏感词库失败", e);
        }

        return words;
    }

    /**
     * 递归计算 DFA 节点数（用于日志统计）
     */
    @SuppressWarnings("unchecked")
    private int countDfaNodes(Map<Character, Map> node) {
        int count = 0;
        for (Map.Entry<Character, Map> entry : node.entrySet()) {
            if (!"isEnd".equals(String.valueOf(entry.getKey()))) {
                count++;
                count += countDfaNodes(entry.getValue());
            }
        }
        return count;
    }
}
