package com.example.btlv1.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "NovelApp.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE roles (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE)");
        db.execSQL("CREATE TABLE users (id TEXT PRIMARY KEY, username TEXT NOT NULL, password TEXT NOT NULL, email TEXT NOT NULL UNIQUE, avatar TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        db.execSQL("CREATE TABLE user_roles (user_id TEXT NOT NULL, role_id INTEGER NOT NULL, PRIMARY KEY (user_id, role_id), FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE novels (id TEXT PRIMARY KEY, title TEXT NOT NULL, author TEXT NOT NULL, description TEXT, cover_url TEXT, type TEXT NOT NULL, status TEXT NOT NULL, uploader_id TEXT NOT NULL, rating_count INTEGER DEFAULT 0, rating_sum INTEGER DEFAULT 0, is_featured INTEGER DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (uploader_id) REFERENCES users(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE novel_genres (novel_id TEXT NOT NULL, genre TEXT NOT NULL, PRIMARY KEY (novel_id, genre), FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE chapters (id TEXT PRIMARY KEY, novel_id TEXT NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, word_count INTEGER DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE ratings (id TEXT PRIMARY KEY, novel_id TEXT NOT NULL, user_id TEXT NOT NULL, score INTEGER CHECK (score >= 1 AND score <= 5), updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE, FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, UNIQUE(novel_id, user_id))");
        db.execSQL("CREATE TABLE comments (id TEXT PRIMARY KEY, novel_id TEXT NOT NULL, user_id TEXT NOT NULL, content TEXT NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE, FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE user_liked_novels (user_id TEXT NOT NULL, novel_id TEXT NOT NULL, PRIMARY KEY (user_id, novel_id), FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, FOREIGN KEY (novel_id) REFERENCES novels(id) ON DELETE CASCADE)");

        db.execSQL("INSERT INTO roles (name) VALUES ('Admin')");
        db.execSQL("INSERT INTO roles (name) VALUES ('User')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE novels ADD COLUMN is_featured INTEGER DEFAULT 0");
        }
    }

    public Cursor getAllUsersWithRoles() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT u.id, u.username, u.email, r.name as role_name FROM users u LEFT JOIN user_roles ur ON u.id = ur.user_id LEFT JOIN roles r ON ur.role_id = r.id";
        return db.rawQuery(query, null);
    }

    public boolean deleteUser(String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("users", "id = ?", new String[]{userId}) > 0;
    }

    public void updateUserRole(String userId, String roleName) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE user_roles SET role_id = (SELECT id FROM roles WHERE name = ?) WHERE user_id = ?", new Object[]{roleName, userId});
    }

    public boolean registerUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE email = ?", new String[]{email});
        if (cursor.getCount() > 0) { cursor.close(); return false; }
        cursor.close();
        String userId = UUID.randomUUID().toString();
        ContentValues v = new ContentValues();
        v.put("id", userId); v.put("username", username); v.put("email", email); v.put("password", password);
        if (db.insert("users", null, v) == -1) return false;
        db.execSQL("INSERT INTO user_roles (user_id, role_id) VALUES (?, (SELECT id FROM roles WHERE name = 'User'))", new Object[]{userId});
        return true;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE username = ? AND password = ?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean updateUser(String userId, String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("username", username); v.put("email", email);
        if (password != null && !password.isEmpty()) v.put("password", password);
        return db.update("users", v, "id = ?", new String[]{userId}) > 0;
    }

    public boolean updateUserAvatar(String userId, String avatarUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("avatar", avatarUri);
        return db.update("users", v, "id = ?", new String[]{userId}) > 0;
    }

    public String getUserRole(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT r.name FROM roles r JOIN user_roles ur ON r.id = ur.role_id JOIN users u ON u.id = ur.user_id WHERE u.username = ?", new String[]{username});
        String role = "User";
        if (cursor.moveToFirst()) role = cursor.getString(0);
        cursor.close();
        return role;
    }

    public void setAdminIfNoneExists(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM user_roles WHERE role_id = (SELECT id FROM roles WHERE name = 'Admin')", null);
        if (cursor.getCount() == 0) {
            db.execSQL("UPDATE user_roles SET role_id = (SELECT id FROM roles WHERE name = 'Admin') WHERE user_id = (SELECT id FROM users WHERE username = ?)", new Object[]{username});
        }
        cursor.close();
    }

    // --- Novel & Chapter ---
    public String addNovel(String title, String author, String desc, String type, String status, String uploaderId, boolean isFeatured, String coverUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        String id = UUID.randomUUID().toString();
        ContentValues v = new ContentValues();
        v.put("id", id); v.put("title", title); v.put("author", author);
        v.put("description", desc); v.put("type", type); v.put("status", status);
        v.put("uploader_id", uploaderId); v.put("is_featured", isFeatured ? 1 : 0);
        v.put("cover_url", coverUrl);
        if (db.insert("novels", null, v) != -1) return id;
        return null;
    }

    public boolean updateNovel(String id, String title, String author, String desc, String type, String status, boolean isFeatured, String coverUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("title", title); v.put("author", author); v.put("description", desc);
        v.put("type", type); v.put("status", status); v.put("is_featured", isFeatured ? 1 : 0);
        if (coverUrl != null) v.put("cover_url", coverUrl);
        return db.update("novels", v, "id = ?", new String[]{id}) > 0;
    }

    public boolean deleteNovel(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("novels", "id = ?", new String[]{id}) > 0;
    }

    public void setNovelGenres(String novelId, List<String> genres) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("novel_genres", "novel_id = ?", new String[]{novelId});
        for (String genre : genres) {
            ContentValues v = new ContentValues();
            v.put("novel_id", novelId); v.put("genre", genre);
            db.insert("novel_genres", null, v);
        }
    }

    public List<String> getNovelGenres(String novelId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<String> genres = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT genre FROM novel_genres WHERE novel_id = ?", new String[]{novelId});
        if (cursor.moveToFirst()) { do { genres.add(cursor.getString(0)); } while (cursor.moveToNext()); }
        cursor.close();
        return genres;
    }

    public boolean addChapter(String novelId, String title, String content) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("id", UUID.randomUUID().toString()); v.put("novel_id", novelId);
        v.put("title", title); v.put("content", content);
        v.put("word_count", content.split("\\s+").length);
        return db.insert("chapters", null, v) != -1;
    }

    public boolean updateChapter(String chapterId, String title, String content) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("title", title); v.put("content", content);
        v.put("word_count", content.split("\\s+").length);
        return db.update("chapters", v, "id = ?", new String[]{chapterId}) > 0;
    }

    public boolean deleteChapter(String chapterId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("chapters", "id = ?", new String[]{chapterId}) > 0;
    }

    public boolean toggleLikeNovel(String userId, String novelId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM user_liked_novels WHERE user_id = ? AND novel_id = ?", new String[]{userId, novelId});
        boolean result;
        if (cursor.getCount() > 0) { db.delete("user_liked_novels", "user_id = ? AND novel_id = ?", new String[]{userId, novelId}); result = false; }
        else { ContentValues v = new ContentValues(); v.put("user_id", userId); v.put("novel_id", novelId); db.insert("user_liked_novels", null, v); result = true; }
        cursor.close();
        return result;
    }

    public boolean isNovelLiked(String userId, String novelId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM user_liked_novels WHERE user_id = ? AND novel_id = ?", new String[]{userId, novelId});
        boolean liked = cursor.getCount() > 0;
        cursor.close();
        return liked;
    }

    public void upsertRating(String userId, String novelId, int score) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT score FROM ratings WHERE user_id = ? AND novel_id = ?", new String[]{userId, novelId});
        if (cursor.moveToFirst()) { db.execSQL("UPDATE ratings SET score = ? WHERE user_id = ? AND novel_id = ?", new Object[]{score, userId, novelId}); }
        else { ContentValues v = new ContentValues(); v.put("id", UUID.randomUUID().toString()); v.put("user_id", userId); v.put("novel_id", novelId); v.put("score", score); db.insert("ratings", null, v); }
        cursor.close();
        updateNovelRatingStats(novelId);
    }

    private void updateNovelRatingStats(String novelId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*), SUM(score) FROM ratings WHERE novel_id = ?", new String[]{novelId});
        if (cursor.moveToFirst()) {
            int count = cursor.getInt(0); int sum = cursor.getInt(1);
            ContentValues v = new ContentValues(); v.put("rating_count", count); v.put("rating_sum", sum);
            db.update("novels", v, "id = ?", new String[]{novelId});
        }
        cursor.close();
    }

    public int getUserRating(String userId, String novelId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT score FROM ratings WHERE user_id = ? AND novel_id = ?", new String[]{userId, novelId});
        int score = 0; if (cursor.moveToFirst()) score = cursor.getInt(0);
        cursor.close();
        return score;
    }

    public boolean addComment(String userId, String novelId, String content) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("id", UUID.randomUUID().toString()); v.put("user_id", userId);
        v.put("novel_id", novelId); v.put("content", content);
        return db.insert("comments", null, v) != -1;
    }

    public Cursor getCommentsByNovel(String novelId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT c.*, u.username FROM comments c JOIN users u ON c.user_id = u.id WHERE c.novel_id = ? ORDER BY c.created_at DESC";
        return db.rawQuery(query, new String[]{novelId});
    }
}
