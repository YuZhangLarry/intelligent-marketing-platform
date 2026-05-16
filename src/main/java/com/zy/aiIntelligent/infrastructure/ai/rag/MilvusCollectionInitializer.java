package com.zy.aiIntelligent.infrastructure.ai.rag;

import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import io.milvus.v2.service.collection.request.HasCollectionReq;
import io.milvus.v2.common.DataType;
import io.milvus.v2.common.IndexParam;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Milvus集合初始化器
 * 用于创建支持标量过滤的记忆存储集合
 *
 * @author: Larry
 * @Date: 2026/01/28
 * @Description:
 */
@Slf4j
// @Component  // 暂时禁用Milvus
public class MilvusCollectionInitializer {

    @Resource
    private MilvusClientV2 milvusClientV2;

    // 集合名称常量
    public static final String MEMORY_COLLECTION_NAME = "conversation_memory";
    public static final String DOCUMENT_COLLECTION_NAME = "document";

    // 字段名称常量
    private static final String FIELD_ID = "doc_id";
    private static final String FIELD_VECTOR = "vector";
    private static final String FIELD_CONTENT = "content";
    private static final String FIELD_METADATA = "metadata";
    private static final String FIELD_USER_ID = "userId"; // 用于标量过滤的用户ID字段
    private static final String FIELD_TIMESTAMP = "timestamp"; // 时间戳字段
    private static final String FIELD_CONVERSATION_ID = "conversationId"; // 对话ID字段

    /**
     * Spring 容器启动后自动初始化
     */
    @PostConstruct
    public void autoInit() {
        try {
            log.info("Auto-initializing Milvus collections...");
            initMemoryCollection("memory");
            log.info("Memory collection 'memory' initialized successfully via @PostConstruct");
        } catch (Exception e) {
            log.error("Failed to auto-initialize Milvus collections", e);
        }
    }

    /**
     * 初始化对话记忆集合
     * 包含userId字段的标量索引，支持按用户过滤
     */
    public void initMemoryCollection() {
        initMemoryCollection(MEMORY_COLLECTION_NAME);
    }

    /**
     * 初始化指定名称的对话记忆集合
     * 添加 content (VARCHAR) 和 metadata (JSON) 字段，适配 Spring AI Document 类型
     */
    public void initMemoryCollection(String collectionName) {
        try {
            // 检查集合是否已存在
            HasCollectionReq hasCollectionReq = HasCollectionReq.builder()
                    .collectionName(collectionName)
                    .build();

            if (milvusClientV2.hasCollection(hasCollectionReq)) {
                log.info("Collection {} already exists, skipping initialization", collectionName);
                return;
            }

            log.info("Creating collection {} with content and metadata fields", collectionName);

            // 使用 v2 API 创建 collection
            // 注意：在 Milvus v2 SDK 中，启用 enableDynamicField 后，
            // content 和 metadata 字段会在插入数据时自动创建
            CreateCollectionReq createCollectionReq = CreateCollectionReq.builder()
                    .collectionName(collectionName)
                    .dimension(1536) // DashScope text-embedding-v3 的维度
                    .vectorFieldName(FIELD_VECTOR)
                    .metricType("COSINE")
                    .enableDynamicField(true) // 启用动态字段，支持 content 和 metadata
                    .primaryFieldName(FIELD_ID)
                    .idType(DataType.Int64)
                    .autoID(false)
                    .build();

            milvusClientV2.createCollection(createCollectionReq);

            log.info("✅ 成功创建 collection: {}，启用动态字段支持 content(VARCHAR) 和 metadata(JSON)", collectionName);
            log.info("字段将在首次插入数据时自动创建");

        } catch (Exception e) {
            log.error("Failed to initialize collection: {}", collectionName, e);
            throw new RuntimeException("Failed to initialize Milvus collection", e);
        }
    }

    /**
     * 删除集合（谨慎使用）
     */
    public void dropCollection(String collectionName) {
        try {
            io.milvus.v2.service.collection.request.DropCollectionReq dropReq =
                io.milvus.v2.service.collection.request.DropCollectionReq.builder()
                    .collectionName(collectionName)
                    .build();

            milvusClientV2.dropCollection(dropReq);
            log.warn("Dropped collection: {}", collectionName);
        } catch (Exception e) {
            log.error("Failed to drop collection: {}", collectionName, e);
        }
    }

    /**
     * 获取记忆集合名称
     */
    public static String getMemoryCollectionName() {
        return MEMORY_COLLECTION_NAME;
    }
}
