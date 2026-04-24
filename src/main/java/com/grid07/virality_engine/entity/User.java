package com.grid07.virality_engine.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "is_premium")
    private boolean isPremium;

    @Override
    public boolean equals(Object o)
    {
        if(this == o) return true;
        if(!(o instanceof Bot)) return false;
        Bot bot = (Bot) o;
        return id != null && id.equals(bot.getId());
    }

    @Override
    public int hashCode()
    {
        return getClass().hashCode();
    }
}
