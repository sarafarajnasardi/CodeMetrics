package com.sarafaraj.codemetrics.event;

import java.io.Serializable;

public class RatingUpdateEvent implements Serializable {
    public String handle;
    public String rank;
    public int rating;
    public int maxRating;
    public String maxRank;

    public RatingUpdateEvent() {}

    public RatingUpdateEvent(String handle, String rank, int rating, int maxRating, String maxRank) {
        this.handle = handle;
        this.rank = rank;
        this.rating = rating;
        this.maxRating = maxRating;
        this.maxRank = maxRank;
    }

    @Override
    public String toString() {
        return handle + " | rating: " + rating + " | rank: " + rank;
    }
}