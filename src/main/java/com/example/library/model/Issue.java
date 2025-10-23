package com.example.library.model;

import java.io.Serializable;

public class Issue implements Serializable {
    private static final long serialVersionUID = 1L;
    public int id;
    public int userId;
    public int bookId;
    public String issueDate;
    public String returnDate;

    public Issue(int id, int userId, int bookId, String issueDate, String returnDate) {
        this.id = id;
        this.userId = userId;
        this.bookId = bookId;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
    }

    public Issue() {}
}
