package com.trainticket.config;

import com.trainticket.algorithm.RouteSearchAlgorithm;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public RouteSearchAlgorithm routeSearchAlgorithm() {
        return new RouteSearchAlgorithm();
    }
}
