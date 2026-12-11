package com.imechanic.back_project.auth.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({AuthTokenProperties.class, SessionProperties.class})
public class AuthConfig {
}
