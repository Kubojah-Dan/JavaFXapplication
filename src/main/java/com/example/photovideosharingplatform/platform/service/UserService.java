package com.example.photovideosharingplatform.platform.service;

import com.example.photovideosharingplatform.platform.dao.UserDao;
import com.example.photovideosharingplatform.platform.model.User;
import com.example.photovideosharingplatform.platform.util.PasswordUtil;
import com.example.photovideosharingplatform.platform.util.SessionManager;
import com.example.photovideosharingplatform.platform.util.ValidationUtil;

/**
 * Service class for user-related business logic (registration, login).
 */
public class UserService {

    private final UserDao userDao;

    public UserService() {
        this.userDao = new UserDao();
    }

    /**
     * Attempts to register a new user.
     * @param username The desired username.
     * @param email The user's email.
     * @param password The user's plaintext password.
     * @return The new User object if successful.
     * @throws Exception if validation fails or username/email is taken.
     */
    public User registerUser(String username, String email, String password) throws Exception {
        // 1. Validate input
        if (!ValidationUtil.isValidUsername(username)) {
            throw new Exception("Invalid username. Must be 3-20 chars, alphanumeric or underscore.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new Exception("Invalid email address format.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new Exception("Invalid password. Must be at least 8 characters.");
        }

        // 2. Check if username is already taken
        if (userDao.findUserByUsername(username) != null) {
            throw new Exception("Username is already taken.");
        }

        // 3. Create user object
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        // Note: We pass the plain password to the DAO, which handles hashing.

        // 4. Attempt to save to database
        User createdUser = userDao.registerUser(newUser, password);
        if (createdUser == null) {
            throw new Exception("Registration failed. Please try again.");
        }

        return createdUser;
    }

    /**
     * Attempts to log in a user.
     * @param username The username.
     * @param password The plaintext password.
     * @return The authenticated User object.
     * @throws Exception if login fails (user not found, password mismatch).
     */
    public User loginUser(String username, String password) throws Exception {
        // 1. Validate input (basic check)
        if (ValidationUtil.isStringEmpty(username) || ValidationUtil.isStringEmpty(password)) {
            throw new Exception("Username and password cannot be empty.");
        }

        // 2. Find user in database
        User user = userDao.findUserByUsername(username);
        if (user == null) {
            throw new Exception("Login failed: User not found.");
        }

        // 3. Check password
        if (PasswordUtil.checkPassword(password, user.getPasswordHash())) {
            // Success! Set the session.
            SessionManager.login(user);
            return user;
        } else {
            // Password mismatch
            throw new Exception("Login failed: Incorrect password.");
        }
    }

    /**
     * Logs out the currently active user.
     */
    public void logout() {
        SessionManager.logout();
    }

    /**
     * Gets a user's details by their ID.
     * @param userId The ID of the user.
     * @return User object or null.
     */
    public User getUserById(int userId) {
        return userDao.findUserById(userId);
    }
}