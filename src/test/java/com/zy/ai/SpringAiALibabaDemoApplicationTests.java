package com.zy.ai;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.fastjson.JSON;
import com.zy.ai.graph.agent.XhsTravelAgent;
import com.zy.ai.service.Demo;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class SpringAiALibabaDemoApplicationTests {
    @Resource
    XhsTravelAgent xhsTravelAgent;

    @Resource
    private Demo demo;


    @Test
    void contextLoads() throws GraphStateException {
        String question = "广州四人三天两夜，预算5k";
        CompiledGraph compiledGraph = xhsTravelAgent.runTravelAssistant();
        Optional<OverAllState> invoke = compiledGraph.invoke(Map.of("input", question));
        Map<String, Object> stringObjectMap = invoke.map(OverAllState::data).orElse(new HashMap<>());
        // 这里可以获取流程中全部的变量
        System.out.println(stringObjectMap.get("input"));
        System.out.println(stringObjectMap.get("travel_content"));
        System.out.println(stringObjectMap.get("city"));
    }

    @Test
    void testDemo() {
        assertDoesNotThrow(() -> {
            demo.test();
        }, "Demo.test() should not throw any exceptions");
    }

}
