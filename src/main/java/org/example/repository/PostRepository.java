package org.example.repository;

import org.example.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long>, JpaSpecificationExecutor<Post> {

    // fills the author dropdown with every author once
    @Query("SELECT DISTINCT p.author FROM Post p ORDER BY p.author")
    List<String> findDistinctAuthors();

    // fills the date dropdown with every created date once
    @Query("SELECT DISTINCT CAST(p.createdAt AS LocalDate) AS createdDate FROM Post p ORDER BY createdDate")
    List<LocalDate> findDistinctDates();
}