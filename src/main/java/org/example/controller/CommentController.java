package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.entity.Comment;
import org.example.service.AccessService;
import org.example.service.CommentService;
import org.example.service.PostService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final PostService postService;
    private final AccessService access;


    @PostMapping("/posts/{postId}/comments")
    public String add(@PathVariable Long postId,
                      @Valid @ModelAttribute Comment comment,
                      BindingResult result,
                      Model model) {
        if (result.hasErrors()) {
            model.addAttribute("post", postService.findById(postId));
            return "posts/view";      // show the post again with the error messages
        }
        commentService.add(postId, comment);
        return "redirect:/posts/" + postId + "#comments";
    }


    @GetMapping("/comments/{id}/edit")
    public String editForm(@PathVariable Long id, Authentication auth, Model model) {                                   //white,edit then white, cancel
        Comment comment = commentService.findById(id);
        access.check(comment.getPost(), auth);
        model.addAttribute("comment", comment);                                                                  //white
        model.addAttribute("commentId", id);                                                                    //edit then white
        model.addAttribute("postId", comment.getPost().getId());                                                //cancel
        return "comments/edit";
    }

    @PostMapping("/comments/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute Comment comment,
                         BindingResult result,
                         Authentication auth,
                         Model model) {
        access.check(commentService.findById(id).getPost(), auth);
        if (result.hasErrors()) {
            model.addAttribute("commentId", id);                                                                       //save2
           model.addAttribute("postId", commentService.findById(id).getPost().getId());                             //edit cancel
            return "comments/edit";
        }
        Long postId = commentService.update(id, comment, auth);
        return "redirect:/posts/" + postId + "#comments";
    }

    @PostMapping("/comments/{id}/delete")
    public String delete(@PathVariable Long id, Authentication auth) {
        access.check(commentService.findById(id).getPost(), auth);
        Long postId = commentService.delete(id);
        return "redirect:/posts/" + postId + "#comments";
    }
}