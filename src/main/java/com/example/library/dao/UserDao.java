package com.example.library.dao;

import com.example.library.DB;
import com.example.library.model.User;

import java.util.Map;

public class UserDao {
    public User findByUsername(String username) {
        Map<Integer, Object> users = DB.getStore().users;
        for (Object o : users.values()) {
            User u = (User) o;
            if (u.username.equals(username)) return u;
        }
        return null;
    }

    public User create(User u) {
        int id = DB.getStore().userSeq++;
        u.id = id;
        DB.getStore().users.put(id, u);
        DB.save();
        return u;
    }
}
