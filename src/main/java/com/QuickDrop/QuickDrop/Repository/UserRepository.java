package com.QuickDrop.QuickDrop.Repository;

import com.QuickDrop.QuickDrop.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);

    // Make sure these exist methods are present
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);;
}
