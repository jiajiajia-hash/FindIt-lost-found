package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.common.PageResult;
import com.findit.dto.HandleReportRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.ReportService;
import com.findit.vo.ReportVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportService reportService;

    @GetMapping
    public ApiResponse<PageResult<ReportVO>> list(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(reportService.adminList(page, size, status));
    }

    @PutMapping("/{id}/handle")
    public ApiResponse<ReportVO> handle(@PathVariable Long id,
                                        @Valid @RequestBody HandleReportRequest request) {
        return ApiResponse.success("举报已处理",
                reportService.handle(id, request, SecurityUtils.requireUserId()));
    }
}
