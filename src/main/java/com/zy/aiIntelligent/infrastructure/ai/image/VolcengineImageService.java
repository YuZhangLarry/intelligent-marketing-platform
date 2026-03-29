package com.zy.aiIntelligent.infrastructure.ai.image;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zy.aiIntelligent.config.VolcengineImageConfig;
import com.zy.aiIntelligent.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 火山引擎文生图服务
 * 使用字节跳动火山引擎的ARK服务进行文生图
 *
 * @author: Larry
 * @Date: 2026/03/04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VolcengineImageService {

    private final VolcengineImageConfig config;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String IMAGE_GENERATION_PATH = "/api/v3/chat/completions";

    /**
     * 生成图片
     *
     * @param request 文生图请求参数
     * @return 生成的图片响应
     */
    public ImageGenerationResponse generateImage(ImageGenerationRequest request) {
        try {
            log.info("开始生成图片，prompt: {}", request.getPrompt());

            // 构建请求体
            Map<String, Object> requestBody = buildRequestBody(request);
            String jsonBody = objectMapper.writeValueAsString(requestBody);

            // 构建请求URL
            String url = buildUrl();

            // 构建请求头
            Map<String, String> headers = buildHeaders(jsonBody);

            // 发送请求
            String response = sendRequest(url, headers, jsonBody);

            // 解析响应
            return parseResponse(response);

        } catch (Exception e) {
            log.error("生成图片失败", e);
            throw new BusinessException("生成图片失败: " + e.getMessage());
        }
    }

    /**
     * 构建请求体
     */
    private Map<String, Object> buildRequestBody(ImageGenerationRequest request) {
        Map<String, Object> body = new HashMap<>();

        // 模型名称 - 使用豆包视觉模型
        body.put("model", "doubao-vision-pro-32k");

        // 构建消息
        List<Map<String, Object>> messages = new ArrayList<>();

        // 用户消息
        Map<String, Object> userMessage = new HashMap<>();
        userMessage.put("role", "user");

        // 构建内容（包含文生图指令）
        List<Map<String, Object>> content = new ArrayList<>();

        // 文本内容
        Map<String, Object> textContent = new HashMap<>();
        textContent.put("type", "text");
        textContent.put("text", buildImagePrompt(request));
        content.add(textContent);

        userMessage.put("content", content);
        messages.add(userMessage);

        body.put("messages", messages);

        // 参数设置
        Map<String, Object> params = new HashMap<>();
        if (request.getWidth() != null) {
            params.put("width", request.getWidth());
        }
        if (request.getHeight() != null) {
            params.put("height", request.getHeight());
        }
        if (request.getCount() != null) {
            params.put("image_count", request.getCount());
        }
        if (request.getPromptWeight() != null) {
            params.put("prompt_weight", request.getPromptWeight());
        }
        if (request.getSeed() != null) {
            params.put("seed", request.getSeed());
        }

        body.put("parameters", params);

        return body;
    }

    /**
     * 构建图片生成提示词
     */
    private String buildImagePrompt(ImageGenerationRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请生成一张图片，描述：");
        prompt.append(request.getPrompt());

        if (request.getNegativePrompt() != null && !request.getNegativePrompt().isEmpty()) {
            prompt.append("\n\n避免的元素：");
            prompt.append(request.getNegativePrompt());
        }

        if (request.getStyle() != null && !request.getStyle().isEmpty()) {
            prompt.append("\n\n风格：");
            prompt.append(request.getStyle());
        }

        return prompt.toString();
    }

    /**
     * 构建请求URL
     */
    private String buildUrl() {
        return "https://" + config.getEndpoint() + IMAGE_GENERATION_PATH;
    }

    /**
     * 构建请求头
     */
    private Map<String, String> headers() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Authorization", "Bearer " + config.getAccessKey());
        return headers;
    }

    /**
     * 构建签名请求头
     */
    private Map<String, String> buildHeaders(String body) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Accept", "application/json");

        try {
            // 计算签名
            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
            String signature = calculateSignature(body, timestamp);

            headers.put("Authorization", "Bearer " + config.getAccessKey());
            headers.put("X-Date", timestamp);
            headers.put("X-Signature", signature);
        } catch (Exception e) {
            log.warn("构建签名失败，使用基础认证", e);
            headers.put("Authorization", "Bearer " + config.getAccessKey());
        }

        return headers;
    }

    /**
     * 计算签名
     */
    private String calculateSignature(String body, String timestamp) throws Exception {
        String secretKey = config.getSecretKey();

        // 解码base64密钥
        byte[] decodedKey = Base64.getDecoder().decode(secretKey);

        // 构建待签名字符串
        String signStr = timestamp + body;

        // HMAC-SHA256签名
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(decodedKey, "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] signBytes = mac.doFinal(signStr.getBytes(StandardCharsets.UTF_8));

        // Base64编码
        return Base64.getEncoder().encodeToString(signBytes);
    }

    /**
     * 发送HTTP请求
     */
    private String sendRequest(String url, Map<String, String> headers, String body) {
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(30000);
            factory.setReadTimeout(120000);

            RestTemplate restTemplate = new RestTemplate(factory);

            HttpEntity<String> requestEntity = new HttpEntity<>(body, convertHeaders(headers));

            ResponseEntity<String> response = restTemplate.exchange(
                    URI.create(url),
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            log.info("响应状态码: {}", response.getStatusCode());
            return response.getBody();

        } catch (Exception e) {
            log.error("发送请求失败", e);
            throw new BusinessException("发送请求失败: " + e.getMessage());
        }
    }

    /**
     * 转换请求头
     */
    private HttpHeaders convertHeaders(Map<String, String> headers) {
        HttpHeaders httpHeaders = new HttpHeaders();
        headers.forEach(httpHeaders::add);
        return httpHeaders;
    }

    /**
     * 解析响应
     */
    private ImageGenerationResponse parseResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);

            ImageGenerationResponse response = new ImageGenerationResponse();

            // 检查是否有错误
            if (root.has("error")) {
                JsonNode error = root.get("error");
                response.setCode(error.get("code").asInt());
                response.setMessage(error.get("message").asText());
                return response;
            }

            response.setCode(200);
            response.setMessage("Success");

            // 获取requestId
            if (root.has("id")) {
                response.setRequestId(root.get("id").asText());
            }

            // 解析图片数据
            List<ImageGenerationResponse.ImageData> images = new ArrayList<>();
            if (root.has("choices")) {
                JsonNode choices = root.get("choices");
                for (JsonNode choice : choices) {
                    JsonNode message = choice.get("message");
                    if (message != null && message.has("content")) {
                        String content = message.get("content").asText();

                        // 尝试从内容中提取图片URL
                        ImageGenerationResponse.ImageData imageData = new ImageGenerationResponse.ImageData();
                        imageData.setUrl(content);
                        images.add(imageData);
                    }
                }
            }

            // 处理直接返回图片URL的情况
            if (images.isEmpty() && root.has("data")) {
                JsonNode data = root.get("data");
                for (JsonNode item : data) {
                    ImageGenerationResponse.ImageData imageData = new ImageGenerationResponse.ImageData();
                    if (item.has("url")) {
                        imageData.setUrl(item.get("url").asText());
                    }
                    if (item.has("b64_image")) {
                        imageData.setB64Image(item.get("b64_image").asText());
                    }
                    if (item.has("index")) {
                        imageData.setIndex(item.get("index").asInt());
                    }
                    images.add(imageData);
                }
            }

            response.setData(images);

            // 解析使用量
            if (root.has("usage")) {
                JsonNode usage = root.get("usage");
                ImageGenerationResponse.Usage usageObj = new ImageGenerationResponse.Usage();
                if (usage.has("prompt_tokens")) {
                    usageObj.setPromptTokens(usage.get("prompt_tokens").asInt());
                }
                if (usage.has("total_tokens")) {
                    usageObj.setTotalTokens(usage.get("total_tokens").asInt());
                }
                response.setUsage(usageObj);
            }

            return response;

        } catch (Exception e) {
            log.error("解析响应失败", e);
            throw new BusinessException("解析响应失败: " + e.getMessage());
        }
    }
}
