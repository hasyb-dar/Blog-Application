package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.entity.Comment;
import org.example.entity.Post;
import org.example.repository.PostRepository;
import org.example.repository.UserRepository;
import org.example.service.AccessService;
import org.example.service.PostService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;
    private final AccessService access;
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    @GetMapping("/create")
    public String showCreateForm(Authentication auth, Model model) {                     //w
        Post post = new Post();
        if (!access.isAdmin(auth)) {
            post.setAuthor(userRepository.findByEmail(auth.getName()).orElseThrow().getName());//see
        }
        model.addAttribute("post", post);
        return "posts/form";
    }

    //@GetMapping("/save")
    @PostMapping("/save")
    public String createPost( @ModelAttribute Post post,
                             @RequestParam(defaultValue = "") String tagNames,
                             Authentication auth) {
        postService.save(post, tagNames, auth);
        return "redirect:/posts";
    }


    @ModelAttribute("isAdmin")
    public boolean isAdmin(Authentication auth) {
        return access.isAdmin(auth);
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Authentication auth, Model model) {
        Post post = postService.findById(id);
        access.check(post, auth);
        model.addAttribute("post", post);
        return "posts/form";
    }

    //@GetMapping("/{id}/edits")
    @PostMapping("/{id}/edits")
    public String updatePost(@PathVariable Long id, @ModelAttribute Post post, Authentication auth) {
        postService.update(id, post, auth);
        return "redirect:/posts";
    }


    @GetMapping("/{id}/delete")
    public String confirmDelete(@PathVariable Long id, Authentication auth, Model model) {
        Post post = postService.findById(id);
        access.check(post, auth);
        model.addAttribute("post", post);
        return "posts/confirm-delete";
    }

    @PostMapping("/{id}/delete")
    public String deletePost(@PathVariable Long id, Authentication auth) {

        postService.delete(id, auth);

        return "redirect:/posts";
    }

    @GetMapping("/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.findById(id));
        model.addAttribute("comment", new Comment());
        return "posts/view";
    }


    @ModelAttribute("authors")
    public List<String> authors(Model model) {
        return postService.getAuthors();
    }

    @ModelAttribute("dates")
    public List<LocalDate> dates() {
        return postService.getDates();
    }


//    @ModelAttribute
//    public void authors(Model model) {
//        model.addAttribute("authors", postService.getAuthors());
//    }

    @ModelAttribute("allTags")
    public List<String> allTags() {
        return postService.getTagNames();
    }


    @GetMapping
    public String listPosts(@RequestParam(defaultValue = "") String keyword,
                            @RequestParam(defaultValue = "") String author,
                            @RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                            @RequestParam(defaultValue = "") String tag,
                            @RequestParam(defaultValue = "desc") String order,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {

        Page<Post> posts = postService.list(keyword, author, date, tag, order, page, 6);

        model.addAttribute("posts", posts);
        model.addAttribute("keyword", keyword);
        model.addAttribute("author", author);
        model.addAttribute("date", date);
        model.addAttribute("tag", tag);
        model.addAttribute("order", order);
        model.addAttribute("currentPage", posts.getNumber());
        model.addAttribute("totalPages", posts.getTotalPages());
        return "posts/lists";
    }

}