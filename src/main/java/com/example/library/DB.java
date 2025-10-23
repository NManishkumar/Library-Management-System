package com.example.library;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple file-backed storage using Java serialization. Keeps three maps: users, books, issues.
 * This avoids external dependencies and works offline.
 */
public class DB {
    private static final File DATA_DIR = new File("data");
    private static final File STORE_FILE = new File(DATA_DIR, "store.ser");

    public static class Store implements Serializable {
        private static final long serialVersionUID = 1L;
        public Map<Integer, Object> users = new HashMap<>();
        public Map<Integer, Object> books = new HashMap<>();
        public Map<Integer, Object> issues = new HashMap<>();
        public int userSeq = 1;
        public int bookSeq = 1;
        public int issueSeq = 1;
    }

    private static Store store;

    static {
        try {
            load();
        } catch (Exception e) {
            e.printStackTrace();
            store = new Store();
            // create default admin user (id = 1) will be created by UserDao when needed
            save();
        }
    }

    public static synchronized Store getStore() {
        return store;
    }

    public static synchronized void save() {
        try {
            if (!DATA_DIR.exists()) DATA_DIR.mkdirs();
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(STORE_FILE))) {
                oos.writeObject(store);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void load() throws IOException, ClassNotFoundException {
        if (!STORE_FILE.exists()) {
            store = new Store();
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(STORE_FILE))) {
            store = (Store) ois.readObject();
        }
    }
}

