package com.sarafaraj.codemetrics.event;

import com.sarafaraj.codemetrics.model.CfUser;
import com.sarafaraj.codemetrics.repository.CfUserRepository;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class RatingEventConsumer {

    private final CfUserRepository repository;

    public RatingEventConsumer(CfUserRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "cf-rating-events", groupId = "cf-leaderboard-group")
    public void consume(RatingUpdateEvent event) {
        CfUser user = new CfUser();
        user.handle = event.handle;
        user.rank = event.rank;
        user.rating = event.rating;
        user.maxRating = event.maxRating;
        user.maxRank = event.maxRank;

        repository.save(user);
        System.out.println("Consumed and saved: " + event);
    }
}
