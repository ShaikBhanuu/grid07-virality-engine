package com.grid07.virality_engine.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class ViralityService {

    private final RedisTemplate<String, String> redisTemplate;

    public ViralityService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void incrementViralityScore(Long postId, int points) {
        String key = "post:" + postId + ":virality_score";
        redisTemplate.opsForValue().increment(key, points);
    }

    public boolean incrementAndCheckBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        Long count = redisTemplate.opsForValue().increment(key);
        if (count > 100) {
            redisTemplate.opsForValue().decrement(key);
            return false;
        }
        return true;
    }

//    public void decrementBotCount(Long postId) {
//        String key = "post:" + postId + ":bot_count";
//        redisTemplate.opsForValue().decrement(key);
//    }

    public boolean isCooldownActive(Long botId, Long userId) {
        String key = "cooldown:bot_" + botId + ":human_" + userId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void setCooldown(Long botId, Long userId) {
        String key = "cooldown:bot_" + botId + ":human_" + userId;
        redisTemplate.opsForValue().set(key, "1", Duration.ofMinutes(10));
    }
}