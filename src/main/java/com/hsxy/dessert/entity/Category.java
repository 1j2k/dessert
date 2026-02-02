package com.hsxy.dessert.entity;

import lombok.Data;
import java.io.Serializable;

@Data

public class Category implements Serializable {
    private static final long serialVersionUID = 484109519481999225L;


    private Integer id;
    private String name;
    private String descp;
}