package com.sarafaraj.codemetrics.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import com.sarafaraj.codemetrics.client.CfClient;
import com.sarafaraj.codemetrics.dto.LeaderboardEntryDTO;
import com.sarafaraj.codemetrics.model.CfUser;
import com.sarafaraj.codemetrics.model.TrackedHandle;
import com.sarafaraj.codemetrics.repository.AppUserRepository;
import com.sarafaraj.codemetrics.repository.CfUserRepository;
import com.sarafaraj.codemetrics.repository.TrackedHandleRepository;

import org.junit.jupiter.api.Test;

class LeaderboardServiceTests {

    private final AppUserRepository appUserRepository = mock(AppUserRepository.class);
    private final TrackedHandleRepository trackedHandleRepository = mock(TrackedHandleRepository.class);
    private final CfUserRepository cfUserRepository = mock(CfUserRepository.class);
    private final CfClient cfClient = mock(CfClient.class);
    private final LeaderboardService service = new LeaderboardService(
        appUserRepository,
        trackedHandleRepository,
        cfUserRepository,
        cfClient
    );

    @Test
    void returnsOnlyRequestedUsersHandlesOrderedByRating() {
        TrackedHandle tourist = tracked("tourist");
        TrackedHandle petr = tracked("Petr");
        CfUser touristUser = user("tourist", 3800, "legendary grandmaster");
        CfUser petrUser = user("Petr", 3500, "legendary grandmaster");

        when(trackedHandleRepository.findByAppUserUsernameIgnoreCase("sara"))
            .thenReturn(List.of(petr, tourist));
        when(cfUserRepository.findAllById(List.of("Petr", "tourist")))
            .thenReturn(List.of(petrUser, touristUser));

        List<LeaderboardEntryDTO> result = service.leaderboardFor("sara");

        assertThat(result).extracting(entry -> entry.handle).containsExactly("tourist", "Petr");
        assertThat(result).extracting(entry -> entry.position).containsExactly(1, 2);
    }

    private TrackedHandle tracked(String handle) {
        TrackedHandle trackedHandle = new TrackedHandle();
        trackedHandle.cfHandle = handle;
        return trackedHandle;
    }

    private CfUser user(String handle, int rating, String rank) {
        CfUser user = new CfUser();
        user.handle = handle;
        user.rating = rating;
        user.rank = rank;
        return user;
    }
}
