package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.service.AccessService;
import org.example.service.PostService;
import org.example.service.TagService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;
    private final PostService postService;
    private final AccessService access;

    // Add tags to a post: only the post's owner or an admin
    @PostMapping("/posts/{postId}/tags")
    public String addTags(@PathVariable Long postId,
                          @RequestParam(defaultValue = "") String tagNames,
                          Authentication auth) {
        access.check(postService.findById(postId), auth);   // 403 if not allowed
        postService.addTags(postId, tagNames);
        return back(postId);
    }

    // Edit form (admin only, enforced by SecurityConfig for /tags/**)
    @GetMapping("/tags/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @RequestParam Long postId,
                           Model model) {
        model.addAttribute("tag", tagService.findById(id));
        model.addAttribute("postId", postId);                                                                         //error after edit
        return "tags/form";
    }

    // Save the edit
    @PostMapping("/tags/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String name,
                         @RequestParam Long postId,
                         Model model) {
        String error = tagService.rename(id, name);
        if (error != null) {
            model.addAttribute("tag", tagService.findById(id));
            model.addAttribute("name", name);
            model.addAttribute("postId", postId);                                                                         //post edit p
            model.addAttribute("error", error);
            return "tags/form";
        }
        return back(postId);
    }

    // Delete the tag (removed from every post)
    @PostMapping("/tags/{id}/delete")
    public String delete(@PathVariable Long id,
                         @RequestParam(required = false) Long postId) {

        tagService.delete(id);
        return back(postId);
    }

    private String back(Long postId) {
        return postId != null ? "redirect:/posts/" + postId : "redirect:/posts";
    }
}