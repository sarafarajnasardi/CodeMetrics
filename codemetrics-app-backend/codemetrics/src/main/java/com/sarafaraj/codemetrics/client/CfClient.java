package com.sarafaraj.codemetrics.client;

import java.util.Collection;
import java.util.List;

import com.sarafaraj.codemetrics.dto.CfResponse;
import com.sarafaraj.codemetrics.event.RatingUpdateEvent;
import com.sarafaraj.codemetrics.exception.ApiException;
import com.sarafaraj.codemetrics.model.CfUser;
import com.sarafaraj.codemetrics.repository.TrackedHandleRepository;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

@Component
public class CfClient {

    private final KafkaTemplate<String, RatingUpdateEvent> kafkaTemplate;
    private final TrackedHandleRepository trackedHandleRepository;

    public CfClient(
        KafkaTemplate<String, RatingUpdateEvent> kafkaTemplate,
        TrackedHandleRepository trackedHandleRepository
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.trackedHandleRepository = trackedHandleRepository;
    }

    public CfUser fetchUser(String handle) {
        CfResponse response = fetchUsers(List.of(handle));
        if (response.result == null || response.result.isEmpty()) {
            throw new ApiException(org.springframework.http.HttpStatus.NOT_FOUND, "Codeforces handle was not found");
        }
        return response.result.getFirst();
    }

    @Scheduled(fixedRate = 60000)
    public void fetchAndPublish() {
        try {
            List<String> handles = trackedHandleRepository.findDistinctCfHandles();
            if (handles.isEmpty()) {
                return;
            }
            CfResponse response = fetchUsers(handles);

            for (CfUser user : response.result) {
                RatingUpdateEvent event = new RatingUpdateEvent(
                    user.handle, user.rank, user.rating, user.maxRating, user.maxRank
                );
                kafkaTemplate.send("cf-rating-events", event.handle, event);
                System.out.println("Published: " + event);
            }
        } catch (HttpClientErrorException exception) {
            System.err.println("CF API rejected the handles batch: " + exception.getResponseBodyAsString());
        } catch (Exception exception) {
            System.err.println("Failed to fetch Codeforces users: " + exception.getMessage());
        }
    }

    private CfResponse fetchUsers(Collection<String> handles) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://codeforces.com/api/user.info?handles=" + String.join(";", handles);
        CfResponse response = restTemplate.getForObject(url, CfResponse.class);

        if (response == null || !"OK".equals(response.status) || response.result == null) {
            String message = response != null && response.comment != null
                ? response.comment
                : "Codeforces returned an invalid response";
            throw new ApiException(org.springframework.http.HttpStatus.NOT_FOUND, message);
        }
        return response;
    }
}
