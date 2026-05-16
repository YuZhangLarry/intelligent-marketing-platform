package com.zy.aiIntelligent.config;
import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import com.zy.aiIntelligent.infrastructure.ai.memory.VectorMemoryAdvisor;
import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam; // Milvus 连接参数
import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import org.springframework.ai.embedding.EmbeddingModel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * @author: Larry
 * @Date: 2025 /11 /30 / 4:27
 * @Description: 配置 Milvus Vector Store
 */
// @Configuration  // 暂时禁用Milvus，目前不需要向量库
public class MiluvsConfig {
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
    /**
     * MilvusClientV2 Bean
     * 用于向量数据库操作
     */
    @Bean
    public MilvusClientV2 milvusClientV2() {
        ConnectConfig connectConfig = ConnectConfig.builder()
                .uri(milvusHost)
                .token(milvusToken)
                .secure(false)
                .connectTimeoutMs(5000L)
                .build();
        return new MilvusClientV2(connectConfig);
    }

    /**
     * RAG 文档向量存储
     * 用于存储和检索 RAG 文档
     */
    @Bean("milvusVectorV2")
    @org.springframework.context.annotation.Primary
    public MilvusVectorStoreV2 milvusVectorStoreV2(MilvusClientV2 milvusClientV2) {
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(apiKey)
                .build();
        EmbeddingModel embeddingModel = new DashScopeEmbeddingModel(dashScopeApi);

        // ✅ 用于 RAG 文档
        return new MilvusVectorStoreV2(milvusClientV2, embeddingModel, "document");
    }

    /**
     * 对话记忆向量存储
     * 专门用于存储和检索用户对话记忆
     */
    @Bean("milvusMemoryVectorStore")
    public MilvusVectorStoreV2 milvusMemoryVectorStore(MilvusClientV2 milvusClientV2) {
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(apiKey)
                .build();
        EmbeddingModel embeddingModel = new DashScopeEmbeddingModel(dashScopeApi);

        // ✅ 用于对话记忆
        return new MilvusVectorStoreV2(milvusClientV2, embeddingModel, "memory");
    }

    /**
     * 配置向量记忆Advisor
     * 自动从Milvus检索和保存用户对话记忆
     */
    @Bean("vectorMemoryAdvisor")
    public VectorMemoryAdvisor vectorMemoryAdvisor(@org.springframework.beans.factory.annotation.Qualifier("milvusMemoryVectorStore") MilvusVectorStoreV2 milvusMemoryVectorStore) {
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(apiKey)
                .build();
        EmbeddingModel embeddingModel = new DashScopeEmbeddingModel(dashScopeApi);

        // ✅ 使用专门的记忆向量存储
        return new VectorMemoryAdvisor(milvusMemoryVectorStore, 10, 0.6);
    }

}