package com.smartdata;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.smartdata.mapper")
public class SmartDataGeneratorApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartDataGeneratorApplication.class, args);
    }
}
