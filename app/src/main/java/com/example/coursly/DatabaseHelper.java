package com.example.coursly;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// DatabaseHelper creates the Coursly database (SQLite) and has all the SQL operations.
// Tables: users, courses, enrollments
public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "Coursly.db", null, 1);
    }

    // Called one time only, when the database is created for the first time
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create Table users(id INTEGER primary key autoincrement, name TEXT, "
                + "email TEXT unique, password TEXT)");

        db.execSQL("create Table courses(id INTEGER primary key autoincrement, title TEXT, "
                + "category TEXT, level TEXT, hours INTEGER, price INTEGER, description TEXT)");

        db.execSQL("create Table enrollments(id INTEGER primary key autoincrement, "
                + "user_id INTEGER, course_id INTEGER, status TEXT, "
                + "FOREIGN KEY(user_id) REFERENCES users(id), "
                + "FOREIGN KEY(course_id) REFERENCES courses(id))");

        // The courses that appear in the app
        addCourse(db, "Java Programming", "Programming", "Beginner", 8, 49,
                "Start programming with Java. You will install the JDK, write your first program, "
                        + "and learn variables, conditions, loops, methods and your first classes.");
        addCourse(db, "Python for Beginners", "Programming", "Beginner", 8, 59,
                "Python is simple to read and fun to write. You will build small useful scripts "
                        + "such as a calculator and a grade checker. No experience needed.");
        addCourse(db, "Learn HTML", "Web", "Beginner", 6, 20,
                "Learn how every web page is built. You will write HTML from zero, add links, "
                        + "images, tables and forms, and finish with your own personal page.");
        addCourse(db, "C / C++ Programming", "Programming", "Intermediate", 5, 60,
                "C and C++ show you how a computer really works. You will learn arrays, "
                        + "pointers and memory, then move to C++ classes and objects.");
        addCourse(db, "UI/UX Design Fundamentals", "Design", "Beginner", 6, 45,
                "Learn how to design screens that people enjoy using: colors, fonts, layout, "
                        + "and how to test your design with real users.");
        addCourse(db, "Introduction to AI", "AI", "Beginner", 7, 55,
                "Understand what Artificial Intelligence is, how machines learn from data, "
                        + "and where AI is used in everyday life.");
    }

    // Called when the database version number changes
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("drop Table if exists enrollments");
        db.execSQL("drop Table if exists courses");
        db.execSQL("drop Table if exists users");
        onCreate(db);
    }

    // Inserts one course (used only inside onCreate)
    private void addCourse(SQLiteDatabase db, String title, String category, String level,
                           int hours, int price, String description) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("title", title);
        contentValues.put("category", category);
        contentValues.put("level", level);
        contentValues.put("hours", hours);
        contentValues.put("price", price);
        contentValues.put("description", description);
        db.insert("courses", null, contentValues);
    }

    // ===================== users table =====================

    // Insert a new user. Returns true if the insert worked.
    public boolean insertUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", name);
        contentValues.put("email", email);
        contentValues.put("password", password);
        long result = db.insert("users", null, contentValues);
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    // Returns true if there is already an account with this email
    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("Select * from users where email = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Returns the user's id and name if the email and password are correct
    // (the cursor is empty if they are wrong)
    public Cursor checkLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("Select id, name from users where email = ? and password = ?",
                new String[]{email, password});
    }

    // ===================== courses table =====================

    // All courses of a category whose title contains the search text.
    // category = "%" means all categories.
    public Cursor getCourses(String category, String search) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("Select id, title, price from courses "
                        + "where category like ? and title like ?",
                new String[]{category, "%" + search + "%"});
    }

    // Only the courses this user bought (with their status)
    public Cursor getMyCourses(int userId, String category, String search) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("Select courses.id, courses.title, courses.price, enrollments.status "
                        + "from courses, enrollments "
                        + "where courses.id = enrollments.course_id and enrollments.user_id = ? "
                        + "and courses.category like ? and courses.title like ?",
                new String[]{String.valueOf(userId), category, "%" + search + "%"});
    }

    // One course by its id
    public Cursor getCourse(int courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("Select * from courses where id = ?",
                new String[]{String.valueOf(courseId)});
    }

    // ===================== enrollments table =====================

    // Returns "In progress", "Completed", or "" if the user did not buy the course
    public String getStatus(int userId, int courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("Select status from enrollments where user_id = ? and course_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(courseId)});
        String status = "";
        if (cursor.moveToFirst()) {
            status = cursor.getString(0);
        }
        cursor.close();
        return status;
    }

    // Insert: the user buys a course
    public boolean buyCourse(int userId, int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("user_id", userId);
        contentValues.put("course_id", courseId);
        contentValues.put("status", "In progress");
        long result = db.insert("enrollments", null, contentValues);
        if (result == -1) {
            return false;
        } else {
            return true;
        }
    }

    // Update: the user marks the course as completed
    public boolean completeCourse(int userId, int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("status", "Completed");
        int rows = db.update("enrollments", contentValues, "user_id = ? and course_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(courseId)});
        if (rows > 0) {
            return true;
        } else {
            return false;
        }
    }

    // Delete: the user removes the course from My Courses
    public boolean removeCourse(int userId, int courseId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("enrollments", "user_id = ? and course_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(courseId)});
        if (rows > 0) {
            return true;
        } else {
            return false;
        }
    }
}
