package com.sarafaraj.codemetrics;


import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class RatingEventConsumer {

    @Autowired
    private CfUserRepository repository;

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
