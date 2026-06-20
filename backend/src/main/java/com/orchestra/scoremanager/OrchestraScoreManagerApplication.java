package com.orchestra.scoremanager;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.orchestra.scoremanager.mapper")
public class OrchestraScoreManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrchestraScoreManagerApplication.class, args);
    }
}
