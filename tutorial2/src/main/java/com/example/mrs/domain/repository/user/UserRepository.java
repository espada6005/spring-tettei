package com.example.mrs.domain.repository.user;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.mrs.domain.model.User;

public interface UserRepository extends JpaRepository<User, String> {
}
