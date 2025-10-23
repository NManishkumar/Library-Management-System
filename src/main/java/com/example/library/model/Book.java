package com.example.library.model;

import java.io.Serializable;

public class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public String title;
    public String author;
    public int total;
    public int available;

    public Book(int id, String title, String author, int total, int available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.total = total;
        this.available = available;
    }

    public Book() {}
}
