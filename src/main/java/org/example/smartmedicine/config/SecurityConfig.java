//此文件为配置文件，用于配置springboot的权限控制
//告诉SpringSecurity那些需要登录验证，那些可以公开访问




package org.example.smartmedicine.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
//标识这是一个配置类，spring会自动扫描并加载
@EnableWebSecurity
//web安全支持
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http.authorizeHttpRequests(auth -> auth
            .anyRequest().permitAll()
        )
        .csrf(csrf -> csrf.disable());

        return http.build();
    }
}

