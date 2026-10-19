package com.example.test3;

public class Animal {
    private String name;
    private int imgResId;

    public Animal(String name, int imgResId) {
        this.name = name;
        this.imgResId = imgResId;
    }

    public String getName() {
        return name;
    }

    public int getImgResId() {
        return imgResId;
    }
}
