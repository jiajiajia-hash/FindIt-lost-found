package com.findit.config;

import com.findit.mapper.MatchRecordMapper;
import com.findit.service.MatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 演示环境首次启动时，用真实算法为已有演示数据生成匹配记录。
 * 只匹配已有数据，不写入任何伪造分数；可通过 MATCH_RECALCULATE_ON_STARTUP=false 关闭。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MatchStartupRunner implements ApplicationRunner {

    private final MatchProperties properties;
    private final MatchRecordMapper matchRecordMapper;
    private final MatchService matchService;

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isRecalculateOnStartup()) {
            return;
        }
        try {
            if (matchRecordMapper.selectCount(null) == 0) {
                log.info("No match records found, calculating matches for demo data...");
                matchService.recalculateAll(false);
                log.info("Initial match calculation completed.");
            }
        } catch (Exception ex) {
            log.warn("Initial match calculation skipped: {}", ex.getMessage());
        }
    }
}
