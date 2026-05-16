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

import java.net.URI;
import java.util.*;

/**
 * 火山引擎图片生成服务
 * 支持文生图、图生图、多图融合
 * 使用字节跳动 Seedream 5.0 模型
 *
 * API文档: https://www.volcengine.com/docs/82379/1366799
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

    // 火山方舟图片生成API endpoint
    private static final String IMAGE_API_URL = "https://ark.cn-beijing.volces.com/api/v3/images/generations";

    /**
     * 营销风格增强提示词模板
     */
    private static final Map<String, String> MARKETING_PROMPTS = new LinkedHashMap<String, String>() {{
        put("电商产品", "professional product photography, studio lighting, clean background, commercial photography style, high quality, detailed");
        put("社交媒体", "vibrant colors, eye-catching, social media optimized, engaging, trendy style, modern aesthetic");
        put("品牌宣传", "premium quality, brand aesthetic, professional composition, elegant, sophisticated, high-end look");
        put("海报广告", "bold composition, advertising style, attention-grabbing, clear focal point, visual impact");
        put("美食餐饮", "appetizing presentation, food photography style, warm lighting, delicious look, gourmet quality");
        put("时尚穿搭", "fashion photography style, editorial quality, stylish, trendy, professional model look");
        put("房地产", "architectural photography, professional real estate style, bright and spacious, interior design quality");
        put("教育培训", "educational illustration style, clear and informative, friendly and approachable, learning environment");
        put("科技数码", "tech product style, sleek design, modern technology aesthetic, innovation, clean and minimalist");
        put("旅游风景", "travel photography style, scenic beauty, vibrant destination look, inviting atmosphere");
    }};

    /**
     * 生成图片
     *
     * @param request 文生图/图生图请求参数
     * @return 生成的图片响应
     */
    public ImageGenerationResponse generateImage(ImageGenerationRequest request) {
        try {
            log.info("开始生成图片，mode: {}, prompt: {}", request.getMode(), request.getPrompt());

            // 构建请求体
            Map<String, Object> requestBody = buildRequestBody(request);
            String jsonBody = objectMapper.writeValueAsString(requestBody);

            log.debug("请求体: {}", jsonBody);

            // 发送请求
            String response = sendRequest(IMAGE_API_URL, buildHeaders(), jsonBody);

            // 解析响应
            return parseResponse(response);

        } catch (Exception e) {
            log.error("生成图片失败", e);
            throw new BusinessException("生成图片失败: " + e.getMessage());
        }
    }

    /**
     * 构建请求体（按照火山方舟API格式）
     */
    private Map<String, Object> buildRequestBody(ImageGenerationRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();

        // 模型名称
        String model = request.getModel();
        if (model == null || model.isEmpty()) {
            model = config.getModel();
        }
        body.put("model", model);

        // 构建提示词（包含营销风格增强）
        String enhancedPrompt = buildEnhancedPrompt(request);
        body.put("prompt", enhancedPrompt);

        // 负面提示词
        if (request.getNegativePrompt() != null && !request.getNegativePrompt().isEmpty()) {
            body.put("negative_prompt", request.getNegativePrompt());
        }

        // 图片尺寸 - 火山引擎要求 WIDTHxHEIGHT 格式
        String size = resolveImageSize(request);
        body.put("size", size);

        // 生成数量
        body.put("n", request.getCount() != null ? request.getCount() : 1);

        // 随机种子
        if (request.getSeed() != null) {
            body.put("seed", request.getSeed());
        }

        // 图生图模式：添加参考图片
        if ("image".equals(request.getMode()) && request.getBinary() != null) {
            // 使用image参数传递base64图片
            body.put("image", request.getBinary());

            // 重绘强度
            if (request.getStrength() != null) {
                body.put("strength", request.getStrength());
            }
        }

        // 多图融合模式
        if ("image_merge".equals(request.getMode()) && request.getImageUrl() != null) {
            body.put("ref_image", request.getImageUrl());
        }

        // 风格参数
        if (request.getStyle() != null && !request.getStyle().isEmpty()) {
            body.put("style", request.getStyle());
        }

        // 返回格式
        if ("b64_json".equals(request.getResponseFormat())) {
            body.put("response_format", "b64_json");
        }

        return body;
    }

    /**
     * 解析图片尺寸
     * 火山引擎API要求size参数必须是 WIDTHxHEIGHT 格式（如 1024x1024）
     * 不支持宽高比格式（如 1:1）
     */
    private String resolveImageSize(ImageGenerationRequest request) {
        // 如果已指定宽高，直接使用
        if (request.getWidth() != null && request.getHeight() != null) {
            return request.getWidth() + "x" + request.getHeight();
        }

        // 宽高比转换为具体像素尺寸
        String aspectRatio = request.getAspectRatio();
        if (aspectRatio != null && !aspectRatio.isEmpty()) {
            switch (aspectRatio) {
                case "1:1":
                    return "1024x1024";
                case "16:9":
                    return "1344x768";
                case "9:16":
                    return "768x1344";
                case "4:3":
                    return "1024x768";
                case "3:4":
                    return "768x1024";
                case "3:2":
                    return "1088x768";
                case "2:3":
                    return "768x1088";
                default:
                    // 默认返回正方形
                    return "1024x1024";
            }
        }

        // 默认尺寸
        return "1024x1024";
    }

    /**
     * 构建增强提示词（包含营销风格）
     */
    private String buildEnhancedPrompt(ImageGenerationRequest request) {
        StringBuilder prompt = new StringBuilder();

        // 原始提示词
        if (request.getPrompt() != null && !request.getPrompt().isEmpty()) {
            prompt.append(request.getPrompt());
        }

        // 添加营销风格增强
        if (request.getMarketingStyle() != null && !request.getMarketingStyle().isEmpty()) {
            String marketingPrompt = MARKETING_PROMPTS.get(request.getMarketingStyle());
            if (marketingPrompt != null) {
                prompt.append(", ").append(marketingPrompt);
            }
        }

        // 添加质量增强词
        prompt.append(", high quality, detailed, professional");

        return prompt.toString();
    }

    /**
     * 构建请求头（使用API Key认证）
     */
    private Map<String, String> buildHeaders() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "application/json");

        // 获取有效的API Key
        String apiKey = config.getEffectiveApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            throw new BusinessException("未配置火山引擎 API Key，请在配置文件中设置 volcengine.visual.api-key");
        }

        // 火山方舟使用 Bearer Token 认证
        headers.put("Authorization", "Bearer " + apiKey);

        return headers;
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
            log.debug("响应内容: {}", responseBody);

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

            // 解析图片数据（火山方舟格式）
            List<ImageGenerationResponse.ImageData> images = new ArrayList<>();
            if (root.has("data")) {
                JsonNode data = root.get("data");
                for (JsonNode item : data) {
                    ImageGenerationResponse.ImageData imageData = new ImageGenerationResponse.ImageData();
                    if (item.has("url")) {
                        imageData.setUrl(item.get("url").asText());
                    }
                    if (item.has("b64_json")) {
                        imageData.setB64Image(item.get("b64_json").asText());
                    }
                    if (item.has("b64_image")) {
                        imageData.setB64Image(item.get("b64_image").asText());
                    }
                    if (item.has("index")) {
                        imageData.setIndex(item.get("index").asInt());
                    }
                    // 解析revised_prompt（AI优化后的提示词）
                    if (item.has("revised_prompt")) {
                        imageData.setRevisedPrompt(item.get("revised_prompt").asText());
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
            log.error("解析响应失败: {}", responseBody, e);
            throw new BusinessException("解析响应失败: " + e.getMessage());
        }
    }

    /**
     * 获取营销风格列表
     */
    public static Map<String, String> getMarketingStyles() {
        return new LinkedHashMap<>(MARKETING_PROMPTS);
    }
}
