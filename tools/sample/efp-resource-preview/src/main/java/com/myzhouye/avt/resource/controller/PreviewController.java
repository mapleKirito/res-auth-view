package com.myzhouye.avt.resource.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import com.myzhouye.avt.resource.service.PreviewService;
import com.myzhouye.efpx.common.core.util.R;

@RestController
@RequestMapping("/avt/preview")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "资源预览")
public class PreviewController {

    private final PreviewService previewService;

    @PostMapping
    @Operation(summary = "获取一次性预览地址")
    public R<String> getOneTimePreviewUrl(@RequestBody PreviewRequest request) {
        try {
            String resourceId = request.getResourceId();
            
            log.info("获取一次性预览地址，资源ID: {}", resourceId);
            
            String previewUrl = previewService.getOneTimePreviewUrl(resourceId);
            
            log.info("生成预览URL成功: {}", previewUrl);
            
            return R.ok(previewUrl);
            
        } catch (Exception e) {
            log.error("获取一次性预览地址失败", e);
            return R.failed("获取预览地址失败");
        }
    }

    @lombok.Data
    public static class PreviewRequest {
        private String resourceId;
    }
}
