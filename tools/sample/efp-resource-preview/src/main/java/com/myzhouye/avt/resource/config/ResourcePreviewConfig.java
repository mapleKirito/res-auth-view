package com.myzhouye.avt.resource.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import javax.annotation.PostConstruct;

@Configuration
@Slf4j
public class ResourcePreviewConfig {

    @PostConstruct
    public void init() {
        log.info("===Resource Preview Module initialized successfully===");
    }
}
