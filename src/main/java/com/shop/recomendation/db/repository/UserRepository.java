package com.shop.recomendation.db.repository;

import com.shop.recomendation.db.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
