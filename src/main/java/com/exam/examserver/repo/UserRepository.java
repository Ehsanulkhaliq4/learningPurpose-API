package com.exam.examserver.repo;

import com.exam.examserver.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
    public User findByUsername(String username);

    public User findByEmailContaining(String email);

    // Duplicate-safe queries: the plain finders above throw when more than one
    // row matches (which happens when old duplicate signups exist in the DB).
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByEmailContaining(String email);
    User findFirstByUsernameOrderByIdAsc(String username);
    User findFirstByEmailContainingOrderByIdAsc(String email);

    Optional<User> findByEmailToken(String id);

}
