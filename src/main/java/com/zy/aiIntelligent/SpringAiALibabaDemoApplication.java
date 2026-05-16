package com.zy.aiIntelligent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan({"com.zy.aiIntelligent.**.mapper", "com.zy.aiIntelligent.domain.ai.repositories"})
@ComponentScan({"com.zy.aiIntelligent"})
public class SpringAiALibabaDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiALibabaDemoApplication.class, args);
    }

}
