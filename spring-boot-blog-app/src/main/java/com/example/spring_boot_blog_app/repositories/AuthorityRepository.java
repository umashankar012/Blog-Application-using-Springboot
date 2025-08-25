package com.example.spring_boot_blog_app.repositories;

import com.example.spring_boot_blog_app.models.Authority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthorityRepository extends JpaRepository<Authority , String> {
    boolean existsByName(String roleUser);
    Authority findByName(String name);
}
