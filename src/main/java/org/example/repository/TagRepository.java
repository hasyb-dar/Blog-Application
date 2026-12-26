package org.example.repository;

import org.example.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByNameIgnoreCase(String name);

    @Query("SELECT t.name FROM Tag t ORDER BY t.name")
    List<String> findAllNames();

    // removes the tag from every post (rows in the post_tags join table)

    @Modifying
    @Query(value = "DELETE FROM post_tags WHERE tag_id = :tagId", nativeQuery = true)
    void removeFromAllPosts(Long tagId);

//    @Modifying
//    @Query("DELETE FROM Post p WHERE :tagId IN (SELECT t.id FROM p.tags t)")
//    void removeFromAllPosts(Long tagId);
}