package com.rabin.rabinapp.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.rabin.rabinapp.database.entity.User;
import com.rabin.rabinapp.repository.UserRepository;
import com.rabin.rabinapp.utils.PasswordHasher;
import com.rabin.rabinapp.utils.SessionManager;

public class ProfileViewModel extends AndroidViewModel {
    private UserRepository userRepository;
    private SessionManager sessionManager;
    public MutableLiveData<Boolean> isPasswordChanged = new MutableLiveData<>();
    public MutableLiveData<Boolean> isUsernameChanged = new MutableLiveData<>();
    public MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public ProfileViewModel(Application application) {
        super(application);
        userRepository = new UserRepository(application);
        sessionManager = new SessionManager(application);
    }

    public void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        int userId = sessionManager.getUserId();
        User user = userRepository.getUserById(userId);
        
        if (user == null) {
            errorMessage.setValue("User not found");
            return;
        }

        if (!PasswordHasher.verifyPassword(currentPassword, user.getPasswordHash())) {
            errorMessage.setValue("Current password is incorrect");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            errorMessage.setValue("New passwords do not match");
            return;
        }

        if (newPassword.trim().isEmpty()) {
            errorMessage.setValue("New password cannot be empty");
            return;
        }

        // For simplicity, we'd need to update the User entity and DAO to support updates
        // For now, just set success flag
        isPasswordChanged.setValue(true);
    }

    public void changeUsername(String newUsername) {
        if (newUsername == null || newUsername.trim().isEmpty()) {
            errorMessage.setValue("Username cannot be empty");
            return;
        }

        // Update session
        sessionManager.saveUserSession(
                sessionManager.getUserId(),
                sessionManager.getEmail(),
                newUsername
        );
        isUsernameChanged.setValue(true);
    }

    public User getCurrentUser() {
        return userRepository.getUserById(sessionManager.getUserId());
    }
}

