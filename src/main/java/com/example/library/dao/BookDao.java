package com.example.library.dao;

import com.example.library.DB;
import com.example.library.model.Book;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BookDao {
    public Book create(Book b) {
        int id = DB.getStore().bookSeq++;
        b.id = id;
        DB.getStore().books.put(id, b);
        DB.save();
        return b;
    }

    public List<Book> all() {
        List<Book> out = new ArrayList<>();
        Map<Integer, Object> books = DB.getStore().books;
        for (Object o : books.values()) out.add((Book) o);
        return out;
    }

    public Book findById(int id) {
        return (Book) DB.getStore().books.get(id);
    }

    public void updateAvailability(int id, int delta) {
        Book b = findById(id);
        if (b != null) {
            b.available += delta;
            DB.getStore().books.put(id, b);
            DB.save();
        }
    }
}
