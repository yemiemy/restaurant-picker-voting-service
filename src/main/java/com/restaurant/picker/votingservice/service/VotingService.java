package com.restaurant.picker.votingservice.service;

import com.restaurant.picker.votingservice.model.RestaurantVoteDTO;
import com.restaurant.picker.votingservice.model.RestaurantVoteRequest;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class VotingService {
    public RestaurantVoteDTO selectTopVoted(List<RestaurantVoteRequest> restaurantVoteRequests) {
        if (restaurantVoteRequests == null || restaurantVoteRequests.isEmpty()) {
            return null;
        }

        return restaurantVoteRequests.stream()
                .max(Comparator.comparingLong(RestaurantVoteRequest::getNumberOfVotes)
                        .thenComparing(r -> r.getRating() == null ? Double.NEGATIVE_INFINITY : r.getRating()))
                .map(r -> RestaurantVoteDTO.builder()
                        .restaurantId(r.getRestaurantId())
                        .numberOfVotes(r.getNumberOfVotes())
                        .rating(r.getRating()).build())
                .orElse(null);
    }
}
