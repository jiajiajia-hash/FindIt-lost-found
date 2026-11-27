package com.findit.vo;

import lombok.Data;

import java.util.List;

@Data
public class HomeLatestVO {
    private List<ItemVO> latestLost;
    private List<ItemVO> latestFound;
}
