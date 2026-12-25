package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Comment;
import org.example.entity.Post;
import org.example.repository.CommentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostService postService;
    // copies only the form fields, so a user can't set id or post through the form
    @Transactional
    public Comment add(Long postId, Comment form) {
        Post post = postService.findById(postId);   // 404 if the post doesn't exist
        Comment comment = new Comment();
        comment.setName(form.getName());
        comment.setEmail(form.getEmail());
        comment.setText(form.getText());
        comment.setPost(post);
        return commentRepository.save(comment);
    }

    public Comment findById(Long id) {
        Optional<Comment> optionalComment = commentRepository.findById(id);
        if (optionalComment.isPresent()) {
            return optionalComment.get();
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        }
    }

//    public Comment findById(Long id) {
//        return commentRepository.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
//    }


    @Transactional
    public Long update(Long id, Comment form, Authentication auth) {

        Comment existing = findById(id);
        existing.setName(form.getName());
        existing.setEmail(form.getEmail());
        existing.setText(form.getText());

        System.out.println("Comment Object:" + existing.getName() +" created "  + existing.getCreatedAt() + "updates  "+ existing.getUpdatedAt());


        commentRepository.save(existing);
        System.out.println("Cmment Object:" + existing.getName() +" created" + existing.getCreatedAt() + "updares "+ existing.getUpdatedAt());

        return existing.getPost().getId();

    }


    @Transactional
    public Long delete(Long id) {
        Comment existing = findById(id);
        Long postId = existing.getPost().getId();
        commentRepository.delete(existing);
        return postId;
    }
}