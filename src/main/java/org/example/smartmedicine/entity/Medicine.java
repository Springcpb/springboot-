package org.example.smartmedicine.entity;

import lombok.Data;

@Data //springboot提供的一个工具包用来自动创造getter等方法
public class Medicine {
    private Integer id;
    private String name;
    private String description;
    private Double price;
    private String category;
    private String imageUrl;
}
