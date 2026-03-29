package com.zy.aiIntelligent.temp;

import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: Larry
 * @Date: 2025 /11 /23 / 23:58
 * @Description:
 */
@Service
public class RagSearch {
    @Resource
    private MilvusVectorStoreV2 milvusVectorStoreV2;
        public List<Document> search(){
         milvusVectorStoreV2.toString();
            Map<Integer,Integer> integerIntegerMap = new HashMap<>();
            SearchRequest searchRequest = SearchRequest.builder()
                    .query("程序员卤管是谁？")
                    .topK(5)
                    .build();
          return milvusVectorStoreV2.similaritySearch(searchRequest);
        }
}
