package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.security.SecurityUtils;
import com.findit.service.HomeService;
import com.findit.vo.HomeLatestVO;
import com.findit.vo.HomeStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    @GetMapping("/stats")
    public ApiResponse<HomeStatsVO> stats() {
        return ApiResponse.success(homeService.stats());
    }

    @GetMapping("/latest")
    public ApiResponse<HomeLatestVO> latest() {
        return ApiResponse.success(homeService.latest(SecurityUtils.currentUserIdOrNull()));
    }
}
