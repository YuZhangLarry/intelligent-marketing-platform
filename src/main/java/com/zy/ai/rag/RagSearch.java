//package com.zy.ai.rag;
//
//import jakarta.annotation.Resource;
//import org.springframework.ai.document.Document;
//import org.springframework.ai.vectorstore.SearchRequest;
//import org.springframework.ai.vectorstore.milvus.MilvusVectorStore;
//import org.springframework.stereotype.Service;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
///**
// * @author: Larry
// * @Date: 2025 /11 /23 / 23:58
// * @Description:
// */
//@Service
//public class RagSearch {
//    @Resource
//    private MilvusVectorStore milvusVectorStore;
//        public List<Document> search(){
//            Map<Integer,Integer> integerIntegerMap = new HashMap<>();
//
//            SearchRequest searchRequest = SearchRequest.builder()
//                    .query("程序员炉管是谁？")
//                    .topK(5)
//                    .build();
//          return milvusVectorStore.similaritySearch(searchRequest);
//        }
//}
