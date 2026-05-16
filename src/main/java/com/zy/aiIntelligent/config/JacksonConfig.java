package com.zy.aiIntelligent.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Jackson 配置
 *
 * @author AI Assistant
 * @since 2026-03-29
 */
@Configuration
public class JacksonConfig {

    /**
     * 主要的 ObjectMapper（美化输出，用于API响应）
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        return mapper;
    }

    /**
     * SSE 专用的紧凑型 ObjectMapper（单行JSON，用于流式响应）
     *
     * SSE 协议要求每个 data 行包含完整的 JSON 对象，不能有多行格式
     * 使用此 ObjectMapper 可以确保 JSON 序列化为单行格式
     */
    @Bean("sseObjectMapper")
    public ObjectMapper sseObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
        // 关键：禁用美化输出，确保JSON为单行格式
        mapper.disable(SerializationFeature.INDENT_OUTPUT);
        return mapper;
    }
}
