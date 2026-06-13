package com.sarafaraj.codemetrics.controller;

import java.security.Principal;
import java.util.List;

import com.sarafaraj.codemetrics.dto.LeaderboardEntryDTO;
import com.sarafaraj.codemetrics.service.LeaderboardService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/api/leaderboard")
    public List<LeaderboardEntryDTO> getLeaderboard(Principal principal) {
        return leaderboardService.leaderboardFor(principal.getName());
    }

    @PostMapping("/api/leaderboard/handles")
    @ResponseStatus(HttpStatus.CREATED)
    public LeaderboardEntryDTO addHandle(@Valid @RequestBody AddHandleRequest request, Principal principal) {
        return leaderboardService.addHandle(principal.getName(), request.handle());
    }

    @DeleteMapping("/api/leaderboard/handles/{handle}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeHandle(@PathVariable String handle, Principal principal) {
        leaderboardService.removeHandle(principal.getName(), handle);
    }

    public record AddHandleRequest(@NotBlank @Size(max = 100) String handle) {}
}
