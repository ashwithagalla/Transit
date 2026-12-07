package com.campuslib.repository;

import com.campuslib.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByCollegeIdAndPassword(String collegeId, String password);
}