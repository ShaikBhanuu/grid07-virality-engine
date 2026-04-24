package com.grid07.virality_engine.scheduler;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class NotificationScheduler {

    private final RedisTemplate<String, String> redisTemplate;
    public NotificationScheduler(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Scheduled(fixedRate = 300000)
    public void sweepPendingNotifications()
    {
        Set<String> keys = redisTemplate.keys("user:*:pending_notifs");
        if (keys == null || keys.isEmpty())
        {
            return;
        }
        for(String key : keys)
        {
            List<String> messages = redisTemplate.opsForList().range(key, 0, -1);
            if (messages == null || messages.isEmpty())
            {
                continue;
            }

            String firstMessage = messages.get(0);
            int othersCount = messages.size() - 1;

            if (othersCount > 0)
            {
               System.out.println("Summarized Push Notification: " + firstMessage + " and " + othersCount + " others interacted with your posts.");
            }
            else
            {
                System.out.println("Summarized Push Notification: " + firstMessage);
            }

            redisTemplate.delete(key);
        }
    }
}
