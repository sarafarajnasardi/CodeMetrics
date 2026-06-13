package com.sarafaraj.codemetrics.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class CfUser {
    
    @Id
    public String handle;

    public String rank;
    public int rating;
    public int maxRating;
    public String maxRank;

    @Override
    public String toString() {
        return handle + " | rating: " + rating + " | rank: " + rank + " | max: " + maxRating + " (" + maxRank + ")";
    }
}