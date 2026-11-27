package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.security.SecurityUtils;
import com.findit.service.ImageService;
import com.findit.vo.ImageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    private final ImageService imageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ImageVO> upload(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success("上传成功", imageService.upload(SecurityUtils.requireUserId(), file));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        imageService.deleteUpload(SecurityUtils.requireUserId(), id);
        return ApiResponse.success();
    }
}
