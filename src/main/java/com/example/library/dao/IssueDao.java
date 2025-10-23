package com.example.library.dao;

import com.example.library.DB;
import com.example.library.model.Issue;

import java.util.Map;

public class IssueDao {
    public Issue issueBook(int userId, int bookId, String issueDate) {
        int id = DB.getStore().issueSeq++;
        Issue is = new Issue(id, userId, bookId, issueDate, null);
        DB.getStore().issues.put(id, is);
        DB.save();
        return is;
    }

    public void returnBook(int issueId, String returnDate) {
        Issue is = (Issue) DB.getStore().issues.get(issueId);
        if (is != null) {
            is.returnDate = returnDate;
            DB.getStore().issues.put(issueId, is);
            DB.save();
        }
    }

    public int countActiveIssuesForBook(int bookId) {
        int c = 0;
        for (Object o : DB.getStore().issues.values()) {
            Issue is = (Issue) o;
            if (is.bookId == bookId && is.returnDate == null) c++;
        }
        return c;
    }
}
