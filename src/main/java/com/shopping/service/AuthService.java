package com.shopping.service;

import com.shopping.dao.UserDao;
import com.shopping.model.Customer;
import com.shopping.model.Role;
import com.shopping.model.User;
import com.shopping.util.PasswordUtil;
import com.shopping.util.SessionContext;
import com.shopping.util.ValidationUtil;

import java.util.List;

/**
 * Handles authentication, self-registration, offline password recovery,
 * profile updates, and RBAC-protected user administration.
 */
public class AuthService {

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User login(String email, String password) {
        if (!ValidationUtil.isNotBlank(email) || !ValidationUtil.isNotBlank(password)) {
            throw new ServiceException("Email and password are required.");
        }
        User user = userDao.findByEmail(email.trim())
            .orElseThrow(() -> new ServiceException("Invalid email or password."));

        if (!user.isActive()) {
            throw new ServiceException("This account has been deactivated. Contact an administrator.");
        }
        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new ServiceException("Invalid email or password.");
        }

        SessionContext.login(user);
        return user;
    }

    public void logout() {
        SessionContext.logout();
    }

    public User registerCustomer(String fullName, String email, String phone, String address,
                                 String password, String confirmPassword,
                                 String securityQuestion, String securityAnswer) {
        if (!ValidationUtil.isNotBlank(fullName)) {
            throw new ServiceException("Full name is required.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new ServiceException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new ServiceException("Please enter a valid phone number (9-15 digits).");
        }
        if (!ValidationUtil.isNotBlank(address)) {
            throw new ServiceException("Address is required.");
        }
        if (!ValidationUtil.isStrongPassword(password)) {
            throw new ServiceException("Password must be at least 6 characters with at least one letter and one digit.");
        }
        if (!password.equals(confirmPassword)) {
            throw new ServiceException("Password and confirmation do not match.");
        }
        if (!ValidationUtil.isNotBlank(securityQuestion) || !ValidationUtil.isNotBlank(securityAnswer)) {
            throw new ServiceException("Security question and answer are required for password recovery.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (userDao.existsByEmail(normalizedEmail)) {
            throw new ServiceException("An account with this email already exists.");
        }

        Customer customer = new Customer(
            0,
            userDao.nextUserCode(Role.CUSTOMER),
            fullName.trim(),
            normalizedEmail,
            phone.trim(),
            address.trim(),
            PasswordUtil.hashPassword(password),
            securityQuestion.trim(),
            PasswordUtil.hashSecurityAnswer(securityAnswer),
            true
        );
        return userDao.insert(customer);
    }

    public String getSecurityQuestionByEmail(String email) {
        if (!ValidationUtil.isValidEmail(email)) {
            throw new ServiceException("Please enter a valid email address.");
        }
        User user = userDao.findByEmail(email.trim())
            .orElseThrow(() -> new ServiceException("No account found with that email address."));
        return user.getSecurityQuestion();
    }

    public void resetPassword(String email, String securityAnswer,
                              String newPassword, String confirmPassword) {
        if (!ValidationUtil.isValidEmail(email)) {
            throw new ServiceException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isNotBlank(securityAnswer)) {
            throw new ServiceException("Security answer is required.");
        }
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            throw new ServiceException("New password must be at least 6 characters with at least one letter and one digit.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ServiceException("New password and confirmation do not match.");
        }

        User user = userDao.findByEmail(email.trim())
            .orElseThrow(() -> new ServiceException("No account found with that email address."));

        if (!PasswordUtil.verifySecurityAnswer(securityAnswer, user.getSecurityAnswerHash())) {
            throw new ServiceException("Incorrect security answer.");
        }

        userDao.updatePassword(user.getId(), PasswordUtil.hashPassword(newPassword));
    }

    public User updateProfile(int userId, String fullName, String email, String phone,
                              String address, String securityQuestion, String newSecurityAnswer) {
        User actor = SessionContext.requireUser();
        if (actor.getId() != userId && !actor.canManageUsers()) {
            throw new ServiceException("You can only edit your own profile.");
        }
        if (!ValidationUtil.isNotBlank(fullName)) {
            throw new ServiceException("Full name is required.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new ServiceException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new ServiceException("Please enter a valid phone number (9-15 digits).");
        }
        if (!ValidationUtil.isNotBlank(address)) {
            throw new ServiceException("Address is required.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (userDao.existsByEmailExcludingId(normalizedEmail, userId)) {
            throw new ServiceException("Another account already uses this email address.");
        }

        User user = userDao.findById(userId)
            .orElseThrow(() -> new ServiceException("User account not found."));
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPhone(phone.trim());
        user.setAddress(address.trim());

        if (ValidationUtil.isNotBlank(securityQuestion)) {
            user.setSecurityQuestion(securityQuestion.trim());
        }
        if (ValidationUtil.isNotBlank(newSecurityAnswer)) {
            user.setSecurityAnswerHash(PasswordUtil.hashSecurityAnswer(newSecurityAnswer));
        }

        userDao.updateProfile(user);
        if (actor.getId() == userId) {
            SessionContext.login(user);
        }
        return user;
    }

    public void changePassword(int userId, String currentPassword,
                               String newPassword, String confirmPassword) {
        User actor = SessionContext.requireUser();
        if (actor.getId() != userId) {
            throw new ServiceException("You can only change your own password.");
        }
        if (!ValidationUtil.isNotBlank(currentPassword)) {
            throw new ServiceException("Current password is required.");
        }
        if (!ValidationUtil.isStrongPassword(newPassword)) {
            throw new ServiceException("New password must be at least 6 characters with at least one letter and one digit.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ServiceException("New password and confirmation do not match.");
        }

        User user = userDao.findById(userId)
            .orElseThrow(() -> new ServiceException("User account not found."));
        if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            throw new ServiceException("Current password is incorrect.");
        }

        String hash = PasswordUtil.hashPassword(newPassword);
        userDao.updatePassword(userId, hash);
        user.setPasswordHash(hash);
        SessionContext.login(user);
    }

    // ---- Admin user management (RBAC protected) ----
    public List<User> listAllUsers() {
        SessionContext.requireAdmin();
        return userDao.findAll();
    }

    public List<User> searchUsers(String keyword, Role roleFilter) {
        SessionContext.requireAdmin();
        return userDao.search(keyword, roleFilter);
    }

    public void setUserActiveStatus(int targetUserId, boolean active) {
        User admin = SessionContext.requireAdmin();
        if (admin.getId() == targetUserId && !active) {
            throw new ServiceException("You cannot deactivate your own administrator account.");
        }
        userDao.updateActiveStatus(targetUserId, active);
    }

    public void deleteUser(int targetUserId) {
        User admin = SessionContext.requireAdmin();
        if (admin.getId() == targetUserId) {
            throw new ServiceException("You cannot delete your own administrator account.");
        }
        userDao.deleteById(targetUserId);
    }
}
