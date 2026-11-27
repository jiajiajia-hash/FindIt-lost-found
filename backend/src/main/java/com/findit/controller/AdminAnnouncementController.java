package com.findit.controller;

import com.findit.common.ApiResponse;
import com.findit.dto.AnnouncementRequest;
import com.findit.security.SecurityUtils;
import com.findit.service.AnnouncementService;
import com.findit.service.OperationLogService;
import com.findit.vo.AnnouncementVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/announcements")
@RequiredArgsConstructor
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;
    private final OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<List<AnnouncementVO>> list() {
        return ApiResponse.success(announcementService.adminList());
    }

    @PostMapping
    public ApiResponse<AnnouncementVO> create(@Valid @RequestBody AnnouncementRequest request) {
        AnnouncementVO vo = announcementService.create(request, SecurityUtils.requireUserId());
        operationLogService.log(SecurityUtils.requireUserId(), "ANNOUNCEMENT_CREATE",
                "ANNOUNCEMENT", vo.getId(), "发布公告「" + vo.getTitle() + "」");
        return ApiResponse.success("公告已创建", vo);
    }

    @PutMapping("/{id}")
    public ApiResponse<AnnouncementVO> update(@PathVariable Long id,
                                              @Valid @RequestBody AnnouncementRequest request) {
        AnnouncementVO vo = announcementService.update(id, request);
        operationLogService.log(SecurityUtils.requireUserId(), "ANNOUNCEMENT_UPDATE",
                "ANNOUNCEMENT", id, "修改公告「" + vo.getTitle() + "」");
        return ApiResponse.success("公告已更新", vo);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<AnnouncementVO> toggleStatus(@PathVariable Long id,
                                                    @RequestParam String status) {
        AnnouncementVO vo = announcementService.toggleStatus(id, status);
        operationLogService.log(SecurityUtils.requireUserId(), "ANNOUNCEMENT_STATUS",
                "ANNOUNCEMENT", id, "公告状态调整为 " + status);
        return ApiResponse.success("公告状态已更新", vo);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        announcementService.delete(id);
        operationLogService.log(SecurityUtils.requireUserId(), "ANNOUNCEMENT_DELETE",
                "ANNOUNCEMENT", id, "删除公告");
        return ApiResponse.success();
    }
}
