package com.example.demo.controller;

import com.example.demo.model.Comment;
import com.example.demo.model.Post;
import com.example.demo.model.User;
import com.example.demo.repository.CommentRepository;
import com.example.demo.repository.PostRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    // Add a comment to a post
    @PostMapping("/add")
    public ResponseEntity<?> addComment(@RequestBody Comment comment, 
                                        @RequestParam Long postId, 
                                        @RequestParam Long userId) {
        Optional<Post> postOptional = postRepository.findById(postId);
        Optional<User> userOptional = userRepository.findById(userId);

        if (postOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Error: Post not found with ID: " + postId);
        }
        if (userOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Error: User not found with ID: " + userId);
        }

        comment.setPost(postOptional.get());
        comment.setAuthor(userOptional.get());
        
        Comment savedComment = commentRepository.save(comment);
        return ResponseEntity.ok("Comment added successfully with ID: " + savedComment.getId());
    }

    // Get all comments for a specific post
    @GetMapping("/post/{postId}")
    public List<Comment> getCommentsByPost(@PathVariable Long postId) {
        return commentRepository.findByPostId(postId);
    }
}