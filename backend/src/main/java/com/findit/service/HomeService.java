package com.findit.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.findit.common.BizConstants;
import com.findit.entity.ClaimRecord;
import com.findit.entity.FoundItem;
import com.findit.entity.LostItem;
import com.findit.entity.MatchRecord;
import com.findit.entity.User;
import com.findit.mapper.ClaimRecordMapper;
import com.findit.mapper.FoundItemMapper;
import com.findit.mapper.LostItemMapper;
import com.findit.mapper.MatchRecordMapper;
import com.findit.mapper.UserMapper;
import com.findit.vo.HomeLatestVO;
import com.findit.vo.HomeStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeService {

    private final UserMapper userMapper;
    private final LostItemMapper lostItemMapper;
    private final FoundItemMapper foundItemMapper;
    private final MatchRecordMapper matchRecordMapper;
    private final ClaimRecordMapper claimRecordMapper;
    private final ItemViewService itemViewService;

    public HomeStatsVO stats() {
        HomeStatsVO vo = new HomeStatsVO();
        vo.setTotalUsers(userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getStatus, 1)));
        vo.setTotalLost(lostItemMapper.selectCount(null));
        vo.setTotalFound(foundItemMapper.selectCount(null));
        vo.setReturnedItems(foundItemMapper.selectCount(Wrappers.<FoundItem>lambdaQuery()
                .eq(FoundItem::getStatus, BizConstants.ItemStatus.RETURNED)));
        vo.setActiveMatches(matchRecordMapper.selectCount(null));
        vo.setPendingClaims(claimRecordMapper.selectCount(Wrappers.<ClaimRecord>lambdaQuery()
                .eq(ClaimRecord::getStatus, BizConstants.ClaimStatus.PENDING)));
        return vo;
    }

    public HomeLatestVO latest(Long viewerId) {
        List<LostItem> lostItems = lostItemMapper.selectList(Wrappers.<LostItem>lambdaQuery()
                .eq(LostItem::getStatus, BizConstants.ItemStatus.ACTIVE)
                .orderByDesc(LostItem::getCreatedAt)
                .last("LIMIT 6"));
        List<FoundItem> foundItems = foundItemMapper.selectList(Wrappers.<FoundItem>lambdaQuery()
                .eq(FoundItem::getStatus, BizConstants.ItemStatus.ACTIVE)
                .orderByDesc(FoundItem::getCreatedAt)
                .last("LIMIT 6"));
        HomeLatestVO vo = new HomeLatestVO();
        vo.setLatestLost(itemViewService.toLostItems(lostItems, viewerId, false));
        vo.setLatestFound(itemViewService.toFoundItems(foundItems, viewerId, false));
        return vo;
    }
}
