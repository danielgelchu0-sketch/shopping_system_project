package com.shopping.dao;

import com.shopping.model.Role;
import com.shopping.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    Optional<User> findById(int id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    List<User> search(String keyword, Role roleFilter);

    boolean existsByEmail(String email);

    boolean existsByEmailExcludingId(String email, int excludeUserId);

    String nextUserCode(Role role);

    User insert(User user);

    void updateProfile(User user);

    void updatePassword(int userId, String newPasswordHash);

    void updateActiveStatus(int userId, boolean active);

    void deleteById(int id);

    int countByRole(Role role);
}
