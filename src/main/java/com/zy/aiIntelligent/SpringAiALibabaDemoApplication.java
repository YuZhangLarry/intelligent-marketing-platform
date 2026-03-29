package com.zy.aiIntelligent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan({"com.zy.aiIntelligent.**.mapper", "com.zy.aiIntelligent.domain.ai.repositories"})
public class
  SpringAiALibabaDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiALibabaDemoApplication.class, args);
    }

}
