package com.sidof;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;


@SpringBootApplication
@EnableEurekaServer
public class DiscoveryApplication {
    static void main() {
        SpringApplication.run(DiscoveryApplication.class);

        IO.println(String.format("Hello and welcome!"));
    }
}
