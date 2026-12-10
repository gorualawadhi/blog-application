package com.telekom.blog_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.telekom.blog_app.entity.Blog;

public interface BlogRepository extends JpaRepository<Blog, Long> {
    
}
