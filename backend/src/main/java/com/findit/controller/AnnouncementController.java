package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.service.AnnouncementService;
import com.findit.vo.AnnouncementVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public ApiResponse<List<AnnouncementVO>> list(
            @RequestParam(defaultValue = "5") int limit) {
        return ApiResponse.success(announcementService.listPublic(limit));
    }
}
