package com.grid07.virality_engine.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class NotificationService {
    private final RedisTemplate<String, String> redisTemplate;

    public NotificationService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void handleBotNotification(Long userId, String botName)
    {
        String cooldownKey = "notif_cooldown:user_" + userId;
        String pendingKey = "user:" + userId + ":pending_notifs";
        String message = "Bot " + botName + " replied to your post";

        boolean isOnCooldown = Boolean.TRUE.equals(redisTemplate.hasKey(cooldownKey));

        if(isOnCooldown)
        {
            redisTemplate.opsForList().rightPush(pendingKey, message);
        } else {
            System.out.println("Push Notifications Sent to User " + userId);
            redisTemplate.opsForValue().set(cooldownKey, "1", Duration.ofMinutes(15));
        }
    }
}
