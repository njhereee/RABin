package com.rabin.rabinapp.repository;

import android.content.Context;
import com.rabin.rabinapp.database.AppDatabase;
import com.rabin.rabinapp.database.dao.UserDao;
import com.rabin.rabinapp.database.entity.User;
import com.rabin.rabinapp.utils.PasswordHasher;

public class UserRepository {
    private UserDao userDao;

    public UserRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        this.userDao = database.userDao();
    }

    public long register(String email, String username, String password) {
        if (userDao.emailExists(email) > 0) {
            return -1; // Email already exists
        }
        String passwordHash = PasswordHasher.hashPassword(password);
        User user = new User(email, username, passwordHash);
        return userDao.insert(user);
    }

    public User login(String email, String password) {
        User user = userDao.getUserByEmail(email);
        if (user != null && PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    public User getUserById(int id) {
        return userDao.getUserById(id);
    }
}

