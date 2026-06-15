package com.neusoft.nep.common;

import com.github.pagehelper.Page;
import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    private long total;
    private int page;
    private int size;
    private List<T> records;

    public static <T> PageResult<T> of(List<T> list) {
        PageResult<T> result = new PageResult<>();
        if (list instanceof Page) {
            Page<T> page = (Page<T>) list;
            result.total = page.getTotal();
            result.page = page.getPageNum();
            result.size = page.getPageSize();
        } else {
            result.total = list.size();
            result.page = 1;
            result.size = list.size();
        }
        result.records = list;
        return result;
    }
}
