package com.zy.aiIntelligent.temp;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;

import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.zy.aiIntelligent.infrastructure.ai.rag.MilvusVectorStoreV2;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class Demo {

    @Value("${spring.ai.dashscope.api-key}")
    private String apiKey;
    @Resource
    @Qualifier("milvusVectorV2")
    private MilvusVectorStoreV2 milvusVectorStoreV2;
    public void test(){
        System.out.println("hello  world");
        System.out.println(apiKey);
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(apiKey)
                .build();
        ChatModel chatModel = DashScopeChatModel.builder()
                .dashScopeApi(dashScopeApi)
                .build();
        // 创建 agent
        ReactAgent agent = ReactAgent.builder()
                .name("weather_agent")
                .model(chatModel)
                .systemPrompt("You are a helpful assistant")
                .build();

        // 运行 agent
        AssistantMessage response = null;
        try {
            response = agent.call("程序员卤管是谁");
        } catch (GraphRunnerException e) {
            throw new RuntimeException(e);
        }
        System.out.println(response.getText());
    }
    public void testClient(){
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(apiKey)
                .build();
        ChatModel chatModel = DashScopeChatModel.builder()
                .dashScopeApi(dashScopeApi)
                .build();
        String answer = "程序员卤管的所有相关信息";
        ChatClient chatClient = ChatClient.create(chatModel);
        String content = chatClient.prompt()
                .messages()
                .user(answer)
                .advisors(QuestionAnswerAdvisor.builder(milvusVectorStoreV2)
                        // 核心：指定检索规则（TopK、相似度阈值、过滤条件）
                        .searchRequest(SearchRequest.builder() // 实际会被用户提问覆盖
                                .topK(3) // 仅返回Top3相关文档
                                .similarityThreshold(0.7)// 过滤相似度<0.7的文档
                                .build())
                        // 非阻塞执行检索（默认true，避免阻塞主线程）
                        .protectFromBlocking(true)
                        // 执行顺序（多顾问时生效）
                        .order(0)
                        .build())
                .call().content();
        System.out.println(content);
    }
}
