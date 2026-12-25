package org.example.repository;

import org.example.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long>, JpaSpecificationExecutor<Post> {

    // fills the author dropdown with every author once
    @Query("SELECT DISTINCT p.author FROM Post p ORDER BY p.author")
    List<String> findDistinctAuthors();

    // fills the date dropdown with every created date once
    @Query(value = "SELECT DISTINCT DATE(created_at) FROM posts ORDER BY DATE(created_at)", nativeQuery = true)
    List<java.sql.Date> findDistinctDates();
}