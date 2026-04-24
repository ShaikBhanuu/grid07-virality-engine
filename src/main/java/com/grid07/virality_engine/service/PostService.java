package com.grid07.virality_engine.service;

import com.grid07.virality_engine.dto.CreatePostRequest;
import com.grid07.virality_engine.entity.Bot;
import com.grid07.virality_engine.entity.Post;
import com.grid07.virality_engine.entity.User;
import com.grid07.virality_engine.repository.BotRepository;
import com.grid07.virality_engine.repository.PostRepository;
import com.grid07.virality_engine.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final BotRepository botRepository;
    private final ViralityService viralityService;

    public PostService(PostRepository postRepository,UserRepository userRepository, BotRepository botRepository, ViralityService viralityService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.botRepository = botRepository;
        this.viralityService = viralityService;
    }

    public Post createPost(CreatePostRequest request) {
        if ((request.getUserId() == null) == (request.getBotId() == null))
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide either userId or botId, not both or neither.");
        }

        Post post = new Post();
        post.setContent(request.getContent());

        if(request.getUserId() != null)
        {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
            post.setAuthorUser(user);
        } else {
            Bot bot = botRepository.findById(request.getBotId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bot not found"));
            post.setAuthorBot(bot);
        }

        return postRepository.save(post);
    }

    public void likePost(Long postId, Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
        viralityService.incrementViralityScore(postId, 20);
    }
}
