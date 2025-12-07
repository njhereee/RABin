package com.rabin.rabinapp.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.rabin.rabinapp.database.entity.User;
import com.rabin.rabinapp.repository.UserRepository;

public class AuthViewModel extends AndroidViewModel {
    private UserRepository userRepository;
    public MutableLiveData<Boolean> isLoginSuccess = new MutableLiveData<>();
    public MutableLiveData<Boolean> isRegisterSuccess = new MutableLiveData<>();
    public MutableLiveData<String> errorMessage = new MutableLiveData<>();
    public MutableLiveData<User> loggedInUser = new MutableLiveData<>();

    public AuthViewModel(Application application) {
        super(application);
        userRepository = new UserRepository(application);
    }

    public void login(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            errorMessage.setValue("Email is required");
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            errorMessage.setValue("Password is required");
            return;
        }

        User user = userRepository.login(email, password);
        if (user != null) {
            loggedInUser.setValue(user);
            isLoginSuccess.setValue(true);
        } else {
            errorMessage.setValue("Invalid email or password");
            isLoginSuccess.setValue(false);
        }
    }

    public void register(String email, String username, String password, String confirmPassword) {
        if (email == null || email.trim().isEmpty()) {
            errorMessage.setValue("Email is required");
            return;
        }
        if (username == null || username.trim().isEmpty()) {
            errorMessage.setValue("Username is required");
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            errorMessage.setValue("Password is required");
            return;
        }
        if (!password.equals(confirmPassword)) {
            errorMessage.setValue("Passwords do not match");
            return;
        }

        long userId = userRepository.register(email, username, password);
        if (userId > 0) {
            isRegisterSuccess.setValue(true);
        } else {
            errorMessage.setValue("Email already exists");
            isRegisterSuccess.setValue(false);
        }
    }
}

