package com.sarafaraj.codemetrics;

import java.util.Collection;
import java.util.List;

import org.springframework.web.client.RestTemplate;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.client.HttpClientErrorException;

@Component
public class CfClient {

    @Autowired
    private KafkaTemplate<String, RatingUpdateEvent> kafkaTemplate;

    @Autowired
    private TrackedHandleRepository trackedHandleRepository;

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
