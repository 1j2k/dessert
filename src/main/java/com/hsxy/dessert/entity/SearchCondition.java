package com.hsxy.dessert.entity;

import lombok.Data;

@Data
public class SearchCondition {
    private Integer catId;
    private String name;
    private String descp;
    private Double price1;
    private Double price2;

    public void setName(String name) {
        // 如果传入的是空字符串，转为 null，避免无效查询
        this.name = (name == null || "".equals(name.trim())) ? null : name;
    }


}