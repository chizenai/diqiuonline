package com.diqiuonline;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.diqiuonline.mapper")
public class DiqiuonlineApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiqiuonlineApplication.class, args);
    }
}
