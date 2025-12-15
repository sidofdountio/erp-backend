package com.sidof.auth.fraud.shop;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;


/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1.0
 * Email    : sidofdountio406@gmail.com
 * Since    : 11/26/25
 * </blockquote></pre>
 */


@Configuration
public class ShopsConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
