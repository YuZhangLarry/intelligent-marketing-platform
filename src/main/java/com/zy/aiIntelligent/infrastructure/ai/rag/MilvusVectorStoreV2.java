package com.zy.aiIntelligent.infrastructure.ai.rag;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import io.milvus.response.QueryResultsWrapper;
import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.common.IndexParam.MetricType;
import io.milvus.v2.service.vector.request.AnnSearchReq;
import io.milvus.v2.service.vector.request.DeleteReq;
import io.milvus.v2.service.vector.request.InsertReq;
import io.milvus.v2.service.vector.request.SearchReq;
import io.milvus.v2.service.vector.request.data.BaseVector;
import io.milvus.v2.service.vector.request.data.FloatVec;
import io.milvus.v2.service.vector.request.ranker.BaseRanker;
import io.milvus.v2.service.vector.request.ranker.RRFRanker;
import io.milvus.v2.service.vector.response.DeleteResp;
import io.milvus.v2.service.vector.response.SearchResp;
import jakarta.annotation.Resource;
import lombok.Builder;
import lombok.Data;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.observation.conventions.VectorStoreSimilarityMetric;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionConverter;
import org.springframework.ai.vectorstore.milvus.MilvusFilterExpressionConverter;
import org.springframework.ai.vectorstore.milvus.MilvusSearchRequest;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

import static com.alibaba.cloud.ai.graph.utils.TryConsumer.log;

@Resource
@Data
@Builder
public class MilvusVectorStoreV2 implements VectorStore {
    private final MilvusClientV2 milvusClient;
    private final EmbeddingModel embeddingModel;
    private final String collectionName;
    public final FilterExpressionConverter filterExpressionConverter = new MilvusFilterExpressionConverter();
    private static final Map<MetricType, VectorStoreSimilarityMetric> SIMILARITY_TYPE_MAPPING;
    private final MetricType metricType = MetricType.COSINE;
    private static final Gson gson = new Gson();
    private final BaseRanker reranker = new RRFRanker(50);
    // 常量提取：避免硬编码，提升可维护性
    private static final String DEFAULT_DATABASE_NAME = "default";
    private static final String DELETE_FAILED_MSG = "Milvus delete operation failed";
    private static final String NULL_RESPONSE_MSG = "Milvus delete response is null";

    public MilvusVectorStoreV2(MilvusClientV2 milvusClient,
                               EmbeddingModel embeddingModel,
                               String collectionName) {
        this.milvusClient = milvusClient;
        this.embeddingModel = embeddingModel;
        this.collectionName = collectionName;
    }


    @Override
    public void add(List<Document> documents) {
        // 准备数据
        List<JsonObject> data = new ArrayList<>();

        for (Document document : documents) {
            // 转换元数据为JsonObject
            Gson gson = new Gson();
            // 转化Metadata
            String jsonString = gson.toJson(document.getMetadata());
            float[] embeddings = this.embeddingModel.embed(Objects.requireNonNull(document.getText()));

            JsonObject jsonObject = new JsonObject();
            // ✅ 添加 doc_id 字段（主键）
            // Milvus 配置为 Int64 类型，必须使用 Long 值
            Long docId;
            String originalId = document.getId();

            if (originalId == null || originalId.isEmpty()) {
                // 如果 document 没有 ID，使用当前时间戳
                docId = System.currentTimeMillis();
            } else {
                // 尝试将 String ID 转换为 Long
                try {
                    // 如果是纯数字字符串，直接转换
                    docId = Long.parseLong(originalId);
                } catch (NumberFormatException e) {
                    // 如果是 UUID 或其他格式，使用 hashCode 或生成新的 Long
                    // 使用字符串的 hashCode 作为 ID（确保正数）
                    docId = (long) originalId.hashCode() & 0xFFFFFFFFL;
                }
            }
            jsonObject.addProperty("doc_id", docId);

            jsonObject.addProperty("content", document.getText());
            jsonObject.addProperty("metadata", jsonString);
            jsonObject.add("vector", new Gson().toJsonTree(embeddings));

            // 提取常用标量字段，支持高效的标量过滤
            // 这些字段既存储在metadata中，也作为独立字段存储
            Map<String, Object> metadata = document.getMetadata();

            // 1. userId字段 - 用于用户级别过滤
            if (metadata.containsKey("userId")) {
                jsonObject.addProperty("userId", metadata.get("userId").toString());
            }

            // 2. timestamp字段 - 用于时间范围过滤
            if (metadata.containsKey("timestamp")) {
                Object timestamp = metadata.get("timestamp");
                if (timestamp instanceof Number) {
                    jsonObject.addProperty("timestamp", ((Number) timestamp).longValue());
                } else {
                    jsonObject.addProperty("timestamp", Long.parseLong(timestamp.toString()));
                }
            }

            // 3. conversationId字段 - 用于会话级别过滤
            if (metadata.containsKey("conversationId")) {
                jsonObject.addProperty("conversationId", metadata.get("conversationId").toString());
            }

            data.add(jsonObject);
        }

        // 执行插入操作
        try {
            InsertReq insertReq = InsertReq.builder()
                    .data(data)
                    .collectionName(collectionName)
                    .build();
            milvusClient.insert(insertReq);
        } catch (Exception e) {
            throw new RuntimeException("Failed to insert documents into Milvus", e);
        }
    }


    @Override
    public List<Document> similaritySearch(@NotNull SearchRequest request) {
        String nativeFilterExpressions = getNativeFilterExpression(request);
        Assert.notNull(request.getQuery(), "Query string must not be null");

        List<BaseVector> queryVectors = Collections.singletonList(new FloatVec(this.embeddingModel.embed(request.getQuery())));

        // 构建搜索请求
        SearchReq.SearchReqBuilder<?, ?> builder = SearchReq.builder()
                .data(queryVectors)
                .topK(request.getTopK())
                .collectionName(collectionName)
                .filter(nativeFilterExpressions)
                .outputFields(getOutputFieldNames())
                .metricType(metricType);

        SearchReq searchReq = builder.build();

        try {
            SearchResp searchResp = this.milvusClient.search(searchReq);
            return processSearchResults(searchResp);
        } catch (Exception e) {
            throw new RuntimeException("Search failed!" + e.getMessage());
        }
    }

    private String getNativeFilterExpression(SearchRequest request) {
        if (request instanceof MilvusSearchRequest milvusReq &&
                StringUtils.hasText(milvusReq.getNativeExpression())) {
            return milvusReq.getNativeExpression();
        }
        return this.getConvertedFilterExpression(request);
    }

    private List<String> getOutputFieldNames() {
        List<String> outFieldNames = new ArrayList();
        outFieldNames.add("doc_id");
        outFieldNames.add("content");
        outFieldNames.add("metadata");
        // 添加标量字段到输出
        outFieldNames.add("userId");
        outFieldNames.add("timestamp");
        outFieldNames.add("conversationId");
        return outFieldNames;
    }

    private AnnSearchReq buildAnnSearchReq(String vectorFieldName, List<BaseVector> vectors,
                                           String expr, String params, int topK) {
        return AnnSearchReq.builder()
                .vectorFieldName(vectorFieldName)
                .vectors(vectors)
                .expr(expr)
                .params(params)
                .topK(topK)
                .build();
    }

    private List<Document> processSearchResults(SearchResp searchResp) {
        List<Document> documents = new ArrayList<>();
        for (List<SearchResp.SearchResult> resultList : searchResp.getSearchResults()) {
            for (SearchResp.SearchResult result : resultList) {
                Document document = buildDocumentFromResult(result);
                documents.add(document);
            }
        }
        return documents;
    }

    private Document buildDocumentFromResult(SearchResp.SearchResult result) {
        Map<String, Object> metadataMap = parseMetadata(result.getEntity().get("metadata"));

        return Document.builder()
                .id(result.getEntity().get("doc_id").toString())
                .text(result.getEntity().get("content").toString())
                .metadata(metadataMap)
                .score(Double.valueOf(result.getScore()))
                .build();
    }

    private Map<String, Object> parseMetadata(Object metadataObj) {
        Map<String, Object> metadataMap = Map.of();
        if (metadataObj == null) {
            return metadataMap;
        }

        try {
            if (metadataObj instanceof JsonObject) {
                Type type = new TypeToken<Map<String, Object>>() {}.getType();
                metadataMap = gson.fromJson((JsonObject) metadataObj, type);
            } else if (metadataObj instanceof String) {
                Type type = new TypeToken<Map<String, Object>>() {}.getType();
                metadataMap = gson.fromJson((String) metadataObj, type);
            }
        } catch (JsonSyntaxException e) {
            log.warn("Failed to parse metadata string as JSON: {}", metadataObj);
        }

        return metadataMap;
    }

    private String getConvertedFilterExpression(SearchRequest request) {
        if (request.getFilterExpression() == null) {
            return "";
        }

        // 使用 Spring AI 的 Converter 转换
        String converted = this.filterExpressionConverter.convertExpression(request.getFilterExpression());

        // 修复：将独立字段的 JSON 访问语法改为直接字段访问
        // Converter 可能生成 metadata["userId"]，但实际存在独立 userId 字段
        converted = converted
                .replace("metadata[\"userId\"]", "userId")
                .replace("metadata['userId']", "userId")
                .replace("metadata[\"conversationId\"]", "conversationId")
                .replace("metadata['conversationId']", "conversationId")
                .replace("metadata[\"timestamp\"]", "timestamp")
                .replace("metadata['timestamp']", "timestamp");

        return converted;
    }


    @Override
    /**
     * 批量删除Milvus集合中指定ID的文档
     *
     * @param idList 待删除文档ID列表（null/空列表会直接返回）
     * @throws IllegalArgumentException 入参构建失败时抛出
     * @throws RuntimeException         Milvus删除操作失败时抛出
     */
    public void delete(@NotNull List<String> idList) {
        // 1. 空值校验：快速失败，避免无效操作
        if (CollectionUtils.isEmpty(idList)) {
            log.warn("Delete skipped: idList is null or empty");
            return;
        }

        // 2. ID去重：优化性能，避免重复删除
        List<String> distinctIds = deduplicateIds(idList);

        // 3. 构建删除请求
        DeleteReq deleteReq = buildDeleteRequest(distinctIds);

        // 4. 执行删除并校验结果
        executeDeleteAndVerify(distinctIds, deleteReq);
    }

    // ======================== 功能拆分：辅助方法（降低主方法复杂度） ========================

    /**
     * ID列表去重，打印去重日志
     */
    private List<String> deduplicateIds(List<String> idList) {
        List<String> distinctIds = idList.stream().distinct().collect(Collectors.toList());

        if (distinctIds.size() < idList.size()) {
            log.info("Removed duplicate IDs | original: {}, distinct: {}",
                    idList.size(), distinctIds.size());
        }
        return distinctIds;
    }

    /**
     * 构建Milvus删除请求
     */
    private DeleteReq buildDeleteRequest(List<String> distinctIds) {
        try {

            List<Long> validLongIds = distinctIds.stream()
                    .map(id -> Long.parseLong(id.trim())) // 字符串转Long
                    .filter(Objects::nonNull) // 过滤转换失败的ID
                    .collect(Collectors.toList());
            List<Object> idsAsObject =validLongIds.stream()
                    .map(id -> (Object) id) // 显式转换为 Object 类型
                    .toList();
            return DeleteReq.builder()
                    .collectionName(collectionName)
                    .ids(idsAsObject) // 修复：直接传去重后的ID列表（原代码错误已修正）
                    .build();
        } catch (Exception e) {
            log.error("Failed to build DeleteReq | distinctIds: {}", distinctIds, e);
            throw new IllegalArgumentException("Invalid delete request parameters", e);
        }
    }

    /**
     * 执行删除操作并校验结果
     */
    private void executeDeleteAndVerify(List<String> distinctIds, DeleteReq deleteReq) {
        try {
            // 执行删除
            DeleteResp deleteResp = milvusClient.delete(deleteReq);

            // 结果非空校验
            if (deleteResp == null) {
                log.error("Delete failed | reason: {}, distinctIds: {}", NULL_RESPONSE_MSG, distinctIds);
                throw new RuntimeException(NULL_RESPONSE_MSG);
            }

            // 删除行数校验
            long deletedCount = deleteResp.getDeleteCnt();
            verifyDeleteCount(distinctIds.size(), deletedCount, distinctIds);

        } catch (IllegalArgumentException e) {
            log.error("Delete failed | reason: invalid parameters", e);
            throw e;
        } catch (Exception e) {
            log.error("Delete failed | collection: {}, distinctIds: {}",
                    collectionName, distinctIds, e);
            throw new RuntimeException(DELETE_FAILED_MSG, e);
        }
    }

    /**
     * 校验删除行数是否匹配
     */
    private void verifyDeleteCount(int requestCount, long actualCount, List<String> distinctIds) {
        if (actualCount != requestCount) {
            log.warn("Delete count mismatch | requested: {}, actual: {}, distinctIds: {}",
                    requestCount, actualCount, distinctIds);
        } else {
            log.info("Delete success | collection: {}, deletedCount: {}",
                    collectionName, actualCount);
        }
    }

    @Override
    public void delete(Filter.Expression filterExpression) {
//        // 根据过滤表达式删除文档
//        String filter = new MilvusFilterExpressionConverter()
//                .convertExpression(filterExpression);
//        milvusClient.delete(collectionName, filter);
    }

    @Override
    public Optional<Object> getNativeClient() {
        return Optional.of(milvusClient);
    }

    private float getResultSimilarity(QueryResultsWrapper.RowRecord rowRecord) {
        Float score = (Float) rowRecord.get("score");
        return (this.metricType != MetricType.IP && this.metricType != MetricType.COSINE)
                ? 1.0F - score
                : score;
    }

    private String getSimilarityMetric() {
        return !SIMILARITY_TYPE_MAPPING.containsKey(this.metricType) ? this.metricType.name() : SIMILARITY_TYPE_MAPPING.get(this.metricType).value();
    }

    static {
        SIMILARITY_TYPE_MAPPING = Map.of(MetricType.COSINE, VectorStoreSimilarityMetric.COSINE, MetricType.L2, VectorStoreSimilarityMetric.EUCLIDEAN, MetricType.IP, VectorStoreSimilarityMetric.DOT);
    }
}