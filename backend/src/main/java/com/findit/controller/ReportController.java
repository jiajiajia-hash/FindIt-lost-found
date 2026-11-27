package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.dto.CreateReportRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.ReportService;
import com.findit.vo.ReportVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public ApiResponse<ReportVO> create(@Valid @RequestBody CreateReportRequest request) {
        return ApiResponse.success("举报已提交",
                reportService.create(request, SecurityUtils.requireUserId()));
    }
}
