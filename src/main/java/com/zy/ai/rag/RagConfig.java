package com.zy.ai.rag;
import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import io.milvus.client.MilvusClient; // Milvus 客户端接口
import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam; // Milvus 连接参数
import io.milvus.param.IndexType;
import io.milvus.param.MetricType;
import io.milvus.param.collection.HasCollectionParam;
import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.milvus.MilvusVectorStore;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert; // 用于断言，确保必填项不为空

import java.time.Duration; // 用于设置 Milvus 连接超时
import java.util.concurrent.TimeUnit;

/**
 * @author: Larry
 * @Date: 2025 /11 /30 / 4:27
 * @Description: 配置 Milvus Vector Store
 */
@Configuration
public class RagConfig {
    // --- Milvus 连接相关的配置项 ---
    // 您可以从 application.properties 或 application.yml 中读取这些配置
    @Value("${milvus.host}")
    private String milvusHost;

    @Value("${milvus.token}")
    private String milvusToken;

    @Value("${spring.ai.dashscope.api-key}")
    private String apiKey;


    /**
     * 构建 MilvusServiceClient Bean
     * @return MilvusServiceClient
     */
    @Bean
    public MilvusServiceClient milvusServiceClient() {

        // 使用 Milvus 官方的客户端配置
        ConnectParam connectParam = ConnectParam.newBuilder()
                .withUri(milvusHost)
                .withToken(milvusToken)
                .build();
        return new MilvusServiceClient(connectParam);
    }
    @Bean("milvusVectorV2")
    public MilvusVectorStoreV2 milvusVectorStoreV2() {
        // 1. 初始化 OpenAI 嵌入模型
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                // 你可能需要在这里配置 DashScope API Key，例如：
                .apiKey(apiKey)
                .build();
        // 2. 创建 DashScopeEmbeddingModel 实例
        //    - 需要传入 DashScopeApi 实例
        //    - 通常还需要指定使用的模型名称，例如 "text-embedding-v1"
        EmbeddingModel embeddingModel = new DashScopeEmbeddingModel(dashScopeApi);
        ConnectConfig connectConfig =ConnectConfig.builder()
                .uri(milvusHost)
                .token(milvusToken)
                .secure(false)
                .connectTimeoutMs(5000L)
                .build();
        MilvusClientV2 milvusClientV2 = new MilvusClientV2(connectConfig);
        return new MilvusVectorStoreV2(milvusClientV2,embeddingModel,"document");
    }


}