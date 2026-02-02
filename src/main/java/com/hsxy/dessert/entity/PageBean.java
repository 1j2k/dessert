package com.hsxy.dessert.entity;

import lombok.Data;

import java.util.List;
@Data

public class PageBean<T> {
    private long total;           // 总记录数
    private int pageNum;          // 当前页码
    private int pageSize;         // 每页大小
    private int pages;            // 总页数（新增！）
    private List<T> list;         // 数据列表

    // 构造函数：自动计算总页数
    public PageBean(long total, int pageNum, int pageSize, List<T> list) {
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.list = list;
        // 计算总页数（避免除零）
        this.pages = (int) (total == 0 ? 0 : (total - 1) / pageSize + 1);
    }


}