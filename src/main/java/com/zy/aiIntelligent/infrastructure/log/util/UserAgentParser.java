package com.zy.aiIntelligent.infrastructure.log.util;

import lombok.Data;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * User-Agent解析工具
 */
public class UserAgentParser {

    private static final Pattern BROWSER_PATTERN = Pattern.compile(
            "(Chrome|Edg|Firefox|Safari|Opera|MSIE|Trident)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern OS_PATTERN = Pattern.compile(
            "(Windows|Macintosh|Android|iPhone|iPad|Linux)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern WINDOWS_VERSION_PATTERN = Pattern.compile(
            "Windows\\s+(NT\\s+\\d+\\.\\d+|10|11|XP|Vista|7|8)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern ANDROID_VERSION_PATTERN = Pattern.compile(
            "Android\\s+([\\d.]+)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern IOS_VERSION_PATTERN = Pattern.compile(
            "(iPhone\\s+OS|iOS)\\s+([\\d._]+)",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * 解析User-Agent字符串
     */
    public static ParsedUserAgent parse(String userAgent) {
        ParsedUserAgent result = new ParsedUserAgent();

        if (userAgent == null || userAgent.isEmpty()) {
            return result;
        }

        // 解析浏览器
        result.setBrowser(extractBrowser(userAgent));

        // 解析操作系统
        result.setOs(extractOs(userAgent));

        return result;
    }

    /**
     * 提取浏览器信息
     */
    private static String extractBrowser(String userAgent) {
        Matcher matcher = BROWSER_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            String browser = matcher.group(1);
            return switch (browser.toUpperCase()) {
                case "EDGE", "EDG" -> "Edge";
                case "MSIE", "TRIDENT" -> "Internet Explorer";
                default -> browser;
            };
        }
        return "Unknown";
    }

    /**
     * 提取操作系统信息
     */
    private static String extractOs(String userAgent) {
        Matcher osMatcher = OS_PATTERN.matcher(userAgent);
        if (osMatcher.find()) {
            String os = osMatcher.group(1);
            return switch (os.toUpperCase()) {
                case "WINDOWS" -> extractWindowsVersion(userAgent);
                case "MACINTOSH" -> "macOS";
                case "ANDROID" -> extractAndroidVersion(userAgent);
                case "IPHONE", "IPAD" -> extractIOSVersion(userAgent);
                default -> os;
            };
        }
        return "Unknown";
    }

    /**
     * 提取Windows版本
     */
    private static String extractWindowsVersion(String userAgent) {
        Matcher matcher = WINDOWS_VERSION_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            String version = matcher.group(1);
            if (version.contains("10") || version.contains("11")) {
                return "Windows " + version.replace("NT ", "");
            }
            if (version.contains("NT 6.1")) return "Windows 7";
            if (version.contains("NT 6.3")) return "Windows 8.1";
            if (version.contains("NT 6.2")) return "Windows 8";
            if (version.contains("NT 6.0")) return "Windows Vista";
            if (version.contains("NT 5.1")) return "Windows XP";
        }
        return "Windows";
    }

    /**
     * 提取Android版本
     */
    private static String extractAndroidVersion(String userAgent) {
        Matcher matcher = ANDROID_VERSION_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            return "Android " + matcher.group(1);
        }
        return "Android";
    }

    /**
     * 提取iOS版本
     */
    private static String extractIOSVersion(String userAgent) {
        Matcher matcher = IOS_VERSION_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            String device = userAgent.contains("iPad") ? "iPadOS" : "iOS";
            return device + " " + matcher.group(2).replace("_", ".");
        }
        return "iOS";
    }

    /**
     * 解析结果
     */
    @Data
    public static class ParsedUserAgent {
        private String browser = "Unknown";
        private String os = "Unknown";
    }
}
