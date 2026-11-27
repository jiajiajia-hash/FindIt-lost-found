package com.findit.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private List<T> records;
    private long total;
    private long page;
    private long size;
    private long pages;

    public static <T> PageResult<T> of(List<T> records, long total, long page, long size) {
        long pages = size <= 0 ? 0 : (long) Math.ceil((double) total / size);
        return new PageResult<>(records, total, page, size, pages);
    }

    public static <T> PageResult<T> of(Page<?> page, List<T> records) {
        return of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }
}
