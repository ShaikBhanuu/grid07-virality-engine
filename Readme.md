# Grid07 Virality Engine

A Spring Boot microservice that manages posts, comments, and bot interactions with Redis-based concurrency guardrails and a smart notification system.

## Tech Stack
- Java 17
- Spring Boot 3.3.5
- PostgreSQL 16 
- Redis 7
- Docker

## Testing the API
- Docker Desktop running
- Java 17 installed
- Postman (import the included grid07-postman-collection.json)

→ Import `grid07-postman-collection.json` into Postman to test all endpoints.

### Setup Steps
1. Run `docker-compose up -d`(start PostgreSQL and Redis)
2. Run `./mvnw spring-boot:run` (Mac/Linux) or `.\mvnw.cmd spring-boot:run` (Windows)
3. Wait for "Started viralityEngineApplication" in console
4. DataSeeder runs automatically - testuser (id =1) and 200 bots are ready
5. Open Postman, import the collection, create a post with userId:1, then test comments and likes

### Stop the Application
Press `Ctrl+C` in the terminal where the app is running.

### Stop Docker Containers
```bash
docker-compose down
```

## EndPoints
### Create a Post
POST /api/posts
```json
{"userId": 1, "content": "Hello world"}
```

### Add a Comment
POST /api/posts/{postId}/comments
```json
{"botId": 1, "userId": null, "content": "Bot comment", "depthLevel": 1}
```

### Like a Post
POST /api/posts/{postId}/like
```json
{"userId": 1}
```
---

## Virality Score

Each interaction updates a Redis key `post:{id}:virality_score` instantly:
- Bot reply = +1
- Human like = +20
- Human comment = +50

---

## Thread Safety - How Atomic Locks Work

### The Problem
When 200 bot requests hit the same post at the same millisecond, without atomic operations two threads can both read count=99, both increment to 100, and both succeed - resulting in 101 or more comments in the database.

### The Solution

**Horizontal Cap (max 100 bot replies per post):**

Redis `INCR` is atomic - it increments and returns the new value in a single operation. Redis is single-threaded internally, so no two threads can get the same value from INCR.

```java
Long count = redisTemplate.opsForValue().increment("post:" + postId + ":bot_count");
if (count > 100) {
        redisTemplate.opsForValue().decrement("post:" + postId + ":bot_count");
    return false;
}
return true;
```
If count comes back as 101, that request is rejected immediately and the counter is decremented back to 100. The database write never happens.

**Vertical Cap (max 20 depth levels):**
Checked before any Redis or DB operation. If depthLevel > 20, request is rejected with 429.

**Cooldown Cap (bot cannot interact with same human more than once per 10 minutes):**
Uses Redis `SET key value EX 600` with `hasKey` check. Cooldown is checked before incrementing bot_count - so if cooldown is active, bot_count is never touched.

### Order of checks in CommentService:
1. Validate input (userId XOR botId)
2. Check vertical cap (depthLevel > 20)
3. Check cooldown (Redis key exists?)
4. Increment and check horizontal cap (Redis INCR)
5. Only if all pass → write to PostgreSQL

This order ensures the database is never written to unless all Redis guardrails pass.

---

## Notification Engine

When a bot interacts with a user's post:
- Check Redis key `notif_cooldown:user_{id}`
- If cooldown active → push message to `user:{id}:pending_notifs` Redis List
- If no cooldown → log "Push Notification Sent to User {id}", set 15-minute TTL key

A `@Scheduled` task runs every 5 minutes, scans all `user:*:pending_notifs` keys, pops all messages per user, and logs: `"Summarized Push Notification: Bot X replied to your post and N others interacted with your posts."` Then deletes the Redis list for that user.

---

## Race Condition test Results

Fired 200 concurrent requests simulating 200 different bots simultaneously:
- SUCCESS: 100
- REJECTED: 100
- DB comment count: 100
- Redis bot_count: 100

The horizontal cap held perfectly under concurrent load.

---

## Statelessness

The Spring Boot application holds zero state in memory. No hashMap, no static variables, no counters in Java. All state lives in Redis. The application can be restarted or scaled horizontally without losing any guardrail state.

---

## Author
MoulaBhanu Shaik | 
shaikmoulabhanu@gmail.com |
[LinkedIn](https://linkedin.com/in/shaik-moulabhanu) | [GitHub](https://github.com/ShaikBhanuu)