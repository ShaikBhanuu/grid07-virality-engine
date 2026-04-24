package com.grid07.virality_engine.controller;

import com.grid07.virality_engine.dto.CreateCommentRequest;
import com.grid07.virality_engine.dto.CreatePostRequest;
import com.grid07.virality_engine.entity.Comment;
import com.grid07.virality_engine.entity.Post;
import com.grid07.virality_engine.service.CommentService;
import com.grid07.virality_engine.service.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final CommentService commentService;

    public PostController(PostService postService, CommentService commentService) {
        this.postService = postService;
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<Post> createPost(@RequestBody CreatePostRequest request)
    {
        Post post = postService.createPost(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<Comment> addComment(@PathVariable Long postId, @RequestBody CreateCommentRequest request)
    {
        Comment comment = commentService.addComment(postId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<String> likePost(@PathVariable Long postId, @RequestBody Map<String, Long> body)
    {
        Long userId = body.get("userId");
        if(userId == null)
        {
            return ResponseEntity.badRequest().body("userId is required");
        }
        postService.likePost(postId, userId);
        return ResponseEntity.ok("Post liked successfully");
    }
}
