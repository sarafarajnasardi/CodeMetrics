package com.sarafaraj.codemetrics.dto;

public class LeaderboardEntryDTO {
    public int position;
    public String handle;
    public int rating;
    public String rank;

    public LeaderboardEntryDTO(int position, String handle, int rating, String rank) {
        this.position = position;
        this.handle = handle;
        this.rating = rating;
        this.rank = rank;
    }
}
