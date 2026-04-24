package com.grid07.virality_engine.service;

import com.grid07.virality_engine.dto.CreateCommentRequest;
import com.grid07.virality_engine.entity.Bot;
import com.grid07.virality_engine.entity.Comment;
import com.grid07.virality_engine.entity.Post;
import com.grid07.virality_engine.entity.User;
import com.grid07.virality_engine.repository.BotRepository;
import com.grid07.virality_engine.repository.CommentRepository;
import com.grid07.virality_engine.repository.PostRepository;
import com.grid07.virality_engine.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final BotRepository botRepository;
    private final ViralityService viralityService;
    private final NotificationService notificationService;

    public CommentService(CommentRepository commentRepository, PostRepository postRepository, UserRepository userRepository, BotRepository botRepository, ViralityService viralityService, NotificationService notificationService)
    {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.botRepository = botRepository;
        this.viralityService = viralityService;
        this.notificationService = notificationService;
    }

    public Comment addComment(Long postId, CreateCommentRequest request)
    {
        if((request.getUserId() == null) == (request.getBotId() == null))
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Provide either userId or botId, not both or neither.");
        }

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Post not found."));

        if (request.getDepthLevel() > 20)
        {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Comment thread depth limit of 20 reached.");
        }

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setContent(request.getContent());
        comment.setDepthLevel(request.getDepthLevel());

        if (request.getBotId() != null)
        {
            Bot bot = botRepository.findById(request.getBotId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Bot not found."));

            // Check cooldown FIRST — before touching bot_count
            if(post.getAuthorUser() != null)
            {
                Long humanId = post.getAuthorUser().getId();
                if(viralityService.isCooldownActive(bot.getId(), humanId))
                {
                    throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Bot cooldown active. Try again after 10 minutes.");
                }
            }

            // Now check + increment bot_count atomically
            boolean allowed = viralityService.incrementAndCheckBotCount(postId);
            if(!allowed)
            {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Bot reply limit of 100 reached for this post.");
            }

            // Both checks passed — set cooldown and notify
            if(post.getAuthorUser() != null)
            {
                Long humanId = post.getAuthorUser().getId();
                viralityService.setCooldown(bot.getId(), humanId);
                notificationService.handleBotNotification(humanId, bot.getName());
            }

            comment.setAuthorBot(bot);
            viralityService.incrementViralityScore(postId, 1);
        }
        else
        {
            User user = userRepository.findById(request.getUserId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found."));
            comment.setAuthorUser(user);
            viralityService.incrementViralityScore(postId, 50);
        }

        return commentRepository.save(comment);
    }
}
