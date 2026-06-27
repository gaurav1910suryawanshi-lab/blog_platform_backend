package com.example.demo.controller;

import com.example.demo.model.Post;
import com.example.demo.model.User;
import com.example.demo.repository.PostRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    // 1. Create a new blog post
    @PostMapping("/create")
    public ResponseEntity<?> createPost(@RequestBody Post post, @RequestParam Long userId) {
        // Find the user who is creating the post
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Error: User not found with ID: " + userId);
        }

        // Link the author to the post and save it
        post.setAuthor(userOptional.get());
        Post savedPost = postRepository.save(post);
        return ResponseEntity.ok("Post created successfully with ID: " + savedPost.getId());
    }

    // 2. Fetch all blog posts
    @GetMapping("/all")
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    } // <-- Added missing closing brace for getAllPosts method

    // 3. EDIT A BLOG POST
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updatePost(@PathVariable Long id, @RequestBody Post postDetails) {
        Optional<Post> postOptional = postRepository.findById(id);
        if (postOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Error: Post not found with ID: " + id);
        }

        Post existingPost = postOptional.get();
        existingPost.setTitle(postDetails.getTitle());
        existingPost.setContent(postDetails.getContent());

        postRepository.save(existingPost);
        return ResponseEntity.ok("Post updated successfully!");
    }

    // 4. DELETE A BLOG POST
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id) {
        Optional<Post> postOptional = postRepository.findById(id);
        if (postOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Error: Post not found with ID: " + id);
        }

        postRepository.delete(postOptional.get());
        return ResponseEntity.ok("Post deleted successfully!");
    }
}