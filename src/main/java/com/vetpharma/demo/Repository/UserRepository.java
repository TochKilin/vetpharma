package com.vetpharma.demo.Repository;

import com.vetpharma.demo.Model.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository {
    boolean existsByUsername(String username);
    boolean existByEmail(String email);
    Optional<User> finByUsername(String username);
}
