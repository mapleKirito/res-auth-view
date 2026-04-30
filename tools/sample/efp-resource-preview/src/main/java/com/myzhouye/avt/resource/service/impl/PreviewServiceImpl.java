package com.myzhouye.avt.resource.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.myzhouye.avt.resource.service.PreviewService;

import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class PreviewServiceImpl implements PreviewService {

    @Value("${preview.ticket.api.url:http://avt.example.com/api/ticket}")
    private String ticketApiUrl;

    @Value("${preview.nginx.url:http://view.example.com}")
    private String nginxUrl;

    private final RestTemplate restTemplate;

    @Override
    public String getOneTimePreviewUrl(String resourceId) {
        try {
            // 1. 调用制票服务获取票据
            String ticket = generateTicket();
            
            // 2. 构建预览数据：资源路径#票据
            String previewData = resourceId + "#tt=" + ticket;
            
            // 3. Base64编码
            String encodedData = Base64.getEncoder().encodeToString(previewData.getBytes());
            
            // 4. 构建完整的预览URL
            return nginxUrl + "/resView?url=" + encodedData;
            
        } catch (Exception e) {
            log.error("生成预览URL失败", e);
            throw new RuntimeException("生成预览URL失败", e);
        }
    }

    private String generateTicket() {
        try {
            String url = ticketApiUrl + "/generate";
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            log.error("获取票据失败", e);
            throw new RuntimeException("获取票据失败", e);
        }
    }
}
