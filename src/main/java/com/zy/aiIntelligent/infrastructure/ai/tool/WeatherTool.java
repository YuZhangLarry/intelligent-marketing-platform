package com.zy.aiIntelligent.infrastructure.ai.tool;

import com.alibaba.fastjson.util.BiFunction;
import org.springframework.ai.chat.model.ToolContext;

/**
 * @author: Larry
 * @Date: 2025 /11 /18 / 0:48
 * @Description:
 */
public class WeatherTool implements BiFunction<String, ToolContext, String> {
    @Override
    public String apply(String city, ToolContext toolContext) {
        return "It's always sunny in " + city + "!";
    }
}
