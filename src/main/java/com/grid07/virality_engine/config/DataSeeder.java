package com.grid07.virality_engine.config;

import com.grid07.virality_engine.entity.Bot;
import com.grid07.virality_engine.entity.User;
import com.grid07.virality_engine.repository.BotRepository;
import com.grid07.virality_engine.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BotRepository botRepository;

    public DataSeeder(UserRepository userRepository, BotRepository botRepository) {
        this.userRepository = userRepository;
        this.botRepository = botRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User user = new User();
            user.setUsername("testuser");
            user.setPremium(false);
            userRepository.save(user);
            System.out.println("Seeded: testuser (id=1)");
        }

        if (botRepository.count() == 0) {
            for (int i = 1; i <= 200; i++) {
                Bot bot = new Bot();
                bot.setName("Bot" + i);
                bot.setPersonaDescription("Test bot " + i);
                botRepository.save(bot);
            }
            System.out.println("Seeded: 200 bots");
        }
    }
}