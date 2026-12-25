package org.example.service;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.example.entity.Post;
import org.example.entity.Tag;
import org.example.entity.User;
import org.example.repository.PostRepository;
import org.example.repository.TagRepository;
import org.example.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final AccessService access;

    @Transactional
    public Post save(Post post, String tagNames, Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        post.setOwner(user);
        if (!access.isAdmin(auth)) {
            post.setAuthor(user.getName());
        }
        post.setTags(resolveTags(tagNames));
        if (post.isPublished() && post.getPublishedAt() == null) {
            post.setPublishedAt(LocalDateTime.now());
        }
        return postRepository.save(post);
    }

    public List<Post> findAll() {
        return postRepository.findAll();
    }

    public Post findById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    @Transactional
    public Post update(Long id, Post updated, Authentication auth) {
        Post existing = findById(id);
        access.check(existing, auth);
        existing.setTitle(updated.getTitle());
        if (access.isAdmin(auth)) {
            existing.setAuthor(updated.getAuthor());  // only an admin can change the author
        }
        existing.setExcerpt(updated.getExcerpt());
        existing.setContent(updated.getContent());
        existing.setPublished(updated.isPublished());
        if (existing.isPublished() && existing.getPublishedAt() == null) {
            existing.setPublishedAt(LocalDateTime.now());
        }
        return postRepository.save(existing);
    }
    @Transactional
    public void addTags(Long postId, String tagNames) {
        Post post = findById(postId);
        post.getTags().addAll(resolveTags(tagNames));
        postRepository.save(post);
    }

    @Transactional
    public void delete(Long id, Authentication auth) {
        Post existing = findById(id);
        access.check(existing, auth);
        postRepository.delete(existing);
    }

//    public List<Post> search(String keyword) {
//        if (keyword == null || keyword.isBlank()) {
//            return postRepository.findAll();
//        }
//        return postRepository.searchByTitleOrAuthor(keyword.trim());
//    }

    public List<String> getAuthors() {

        return postRepository.findDistinctAuthors();
    }
    public List<LocalDate> getDates() {

        List<java.sql.Date> dates = postRepository.findDistinctDates();

        List<LocalDate> result = new ArrayList<>();

        for (java.sql.Date date : dates) {
            result.add(date.toLocalDate());
        }

        return result;
    }



    public List<String> getTagNames() {
        return tagRepository.findAllNames();
    }


    private Set<Tag> resolveTags(String tagNames) {
        Set<Tag> tags = new LinkedHashSet<>();
        if (tagNames == null || tagNames.isBlank()) {
            return tags;
        }
        String[] tagArray = tagNames.split(",");
        for (String name : tagArray) {
            name = name.trim().toLowerCase();
            if (name.isEmpty()) {
                continue;
            }
            Tag tag = tagRepository.findByNameIgnoreCase(name).orElse(null);
            if (tag == null) {
                tag = new Tag();
                tag.setName(name);
                tag = tagRepository.save(tag);
            }
            tags.add(tag);
        }
        return tags;
    }

    public Page<Post> list(String keyword, String author, LocalDate date,
                           String tag, String order, int page, int size) {

        Specification<Post> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // search: title, content, author or tag name
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                Join<Post, Tag> keywordTag = root.join("tags", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.get("content")), like),
                        cb.like(cb.lower(root.get("author")), like),
                        cb.like(cb.lower(keywordTag.get("name")), like)));
                //query.distinct(true);
            }
            // filter: author
            if (author != null && !author.isBlank()) {
                predicates.add(cb.equal(root.get("author"), author));
            }
            // filter: created date
            if (date != null) {
                predicates.add(cb.between(root.get("createdAt"),
                        date.atStartOfDay(), date.atTime(LocalTime.MAX)));
            }
            // filter: tag
            if (tag != null && !tag.isBlank()) {
                Join<Post, Tag> filterTag = root.join("tags", JoinType.INNER);
                predicates.add(cb.equal(cb.lower(filterTag.get("name")), tag.trim().toLowerCase()));
                //query.distinct(true);
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = "asc".equalsIgnoreCase(order)
                ? Sort.by(Sort.Order.asc("publishedAt"), Sort.Order.asc("createdAt"))
                : Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("createdAt"));

        return postRepository.findAll(spec, PageRequest.of(Math.max(page, 0), size, sort));
    }
}