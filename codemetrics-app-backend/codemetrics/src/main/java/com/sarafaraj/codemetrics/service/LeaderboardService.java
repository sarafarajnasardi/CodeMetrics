package com.sarafaraj.codemetrics.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.sarafaraj.codemetrics.client.CfClient;
import com.sarafaraj.codemetrics.dto.LeaderboardEntryDTO;
import com.sarafaraj.codemetrics.exception.ApiException;
import com.sarafaraj.codemetrics.model.AppUser;
import com.sarafaraj.codemetrics.model.CfUser;
import com.sarafaraj.codemetrics.model.TrackedHandle;
import com.sarafaraj.codemetrics.repository.AppUserRepository;
import com.sarafaraj.codemetrics.repository.CfUserRepository;
import com.sarafaraj.codemetrics.repository.TrackedHandleRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaderboardService {

    private final AppUserRepository appUserRepository;
    private final TrackedHandleRepository trackedHandleRepository;
    private final CfUserRepository cfUserRepository;
    private final CfClient cfClient;

    public LeaderboardService(
        AppUserRepository appUserRepository,
        TrackedHandleRepository trackedHandleRepository,
        CfUserRepository cfUserRepository,
        CfClient cfClient
    ) {
        this.appUserRepository = appUserRepository;
        this.trackedHandleRepository = trackedHandleRepository;
        this.cfUserRepository = cfUserRepository;
        this.cfClient = cfClient;
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntryDTO> leaderboardFor(String username) {
        List<TrackedHandle> trackedHandles = trackedHandleRepository.findByAppUserUsernameIgnoreCase(username);
        Map<String, CfUser> users = cfUserRepository
            .findAllById(trackedHandles.stream().map(tracked -> tracked.cfHandle).toList())
            .stream()
            .collect(Collectors.toMap(user -> user.handle, Function.identity()));

        List<CfUser> sortedUsers = trackedHandles.stream()
            .map(tracked -> users.get(tracked.cfHandle))
            .filter(java.util.Objects::nonNull)
            .sorted(Comparator.comparingInt((CfUser user) -> user.rating).reversed()
                .thenComparing(user -> user.handle, String.CASE_INSENSITIVE_ORDER))
            .toList();

        int[] position = {1};
        return sortedUsers.stream()
            .map(user -> new LeaderboardEntryDTO(position[0]++, user.handle, user.rating, user.rank))
            .toList();
    }

    @Transactional
    public LeaderboardEntryDTO addHandle(String username, String requestedHandle) {
        AppUser appUser = appUserRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User is not authenticated"));

        String handle = requestedHandle.trim();
        if (trackedHandleRepository.existsByAppUserAndCfHandleIgnoreCase(appUser, handle)) {
            throw new ApiException(HttpStatus.CONFLICT, "Handle is already on your leaderboard");
        }

        CfUser cfUser = cfClient.fetchUser(handle);
        if (trackedHandleRepository.existsByAppUserAndCfHandleIgnoreCase(appUser, cfUser.handle)) {
            throw new ApiException(HttpStatus.CONFLICT, "Handle is already on your leaderboard");
        }
        cfUserRepository.save(cfUser);

        TrackedHandle trackedHandle = new TrackedHandle();
        trackedHandle.appUser = appUser;
        trackedHandle.cfHandle = cfUser.handle;
        trackedHandle.addedAt = Instant.now();
        trackedHandleRepository.save(trackedHandle);

        return new LeaderboardEntryDTO(0, cfUser.handle, cfUser.rating, cfUser.rank);
    }

    @Transactional
    public void removeHandle(String username, String handle) {
        AppUser appUser = appUserRepository.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User is not authenticated"));
        if (trackedHandleRepository.deleteByAppUserAndCfHandleIgnoreCase(appUser, handle) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Handle is not on your leaderboard");
        }
    }
}
