package com.telekom.blog_app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.telekom.blog_app.dto.CreateBlogRequest;
import com.telekom.blog_app.dto.UpdateBlogRequest;
import com.telekom.blog_app.entity.Blog;
import com.telekom.blog_app.exception.BlogNotFoundException;
import com.telekom.blog_app.repository.BlogRepository;

@Service
public class BlogService {
    private final BlogRepository blogRepository;

    public BlogService(BlogRepository blogRepository) {
        this.blogRepository = blogRepository;
    }

    public Blog createBlog(CreateBlogRequest request) {
        Blog blog = new Blog();
        blog.setUserId(request.getUserId());
        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        return blogRepository.save(blog);
    }

    public List<Blog> getAllBlogs() {
        return blogRepository.findAll();
    }

    public Blog getBlogById(Long id) {
        return blogRepository.findById(id)
                .orElseThrow(() -> new BlogNotFoundException("Blog Not Found with id: " + id));
    }

    public Blog updateBlog(Long id, UpdateBlogRequest updatedBlog) {
        Blog blog = getBlogById(id);
        blog.setUserId(updatedBlog.getUserId());
        blog.setTitle(updatedBlog.getTitle());
        blog.setContent(updatedBlog.getContent());

        return blogRepository.save(blog);
    }

    public void deleteBlog(Long id) {
        Blog blog = getBlogById(id);
        blogRepository.delete(blog);
    }
}
