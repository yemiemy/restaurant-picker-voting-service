package com.restaurant.picker.votingservice.service;

import com.restaurant.picker.votingservice.model.RestaurantVoteDTO;
import com.restaurant.picker.votingservice.model.RestaurantVoteRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class VotingServiceTest {

    @Autowired
    private VotingService votingService;

    @Test
    public void testSuccessfulVote() {
        // arrange
        List<RestaurantVoteRequest> restaurantVoteRequests = List.of(
                RestaurantVoteRequest.builder().restaurantId("some-restaurant1").numberOfVotes(7L).build(),
                RestaurantVoteRequest.builder().restaurantId("some-restaurant2").numberOfVotes(4L).build(),
                RestaurantVoteRequest.builder().restaurantId("some-restaurant3").numberOfVotes(2L).build(),
                RestaurantVoteRequest.builder().restaurantId("some-restaurant4").numberOfVotes(8L).build()
        );

        // act
        RestaurantVoteDTO result = votingService.selectTopVoted(restaurantVoteRequests);

        // assert
        assertThat(result).isNotNull();
        assertThat(result.getRestaurantId()).isEqualTo("some-restaurant4");
        assertThat(result.getNumberOfVotes()).isEqualTo(8);
    }

    @Test
    public void shouldSelectRestaurantWithHighestRatingWhenAllHaveEqualVotes() {
        // arrange
        List<RestaurantVoteRequest> restaurantVoteRequests = List.of(
                RestaurantVoteRequest.builder().restaurantId("some-restaurant1").numberOfVotes(2L).rating(4.6).build(),
                RestaurantVoteRequest.builder().restaurantId("some-restaurant2").numberOfVotes(2L).rating(4.1).build(),
                RestaurantVoteRequest.builder().restaurantId("some-restaurant3").numberOfVotes(2L).rating(4.0).build(),
                RestaurantVoteRequest.builder().restaurantId("some-restaurant4").numberOfVotes(2L).rating(4.5).build()
        );

        // act
        RestaurantVoteDTO result = votingService.selectTopVoted(restaurantVoteRequests);

        // assert
        assertThat(result).isNotNull();
        assertThat(result.getRestaurantId()).isEqualTo("some-restaurant1");
        assertThat(result.getNumberOfVotes()).isEqualTo(2);
        assertThat(result.getRating()).isEqualTo(4.6);
    }

    @Test
    public void testNoVotesWhenEmptyListIsProvided() {
        // arrange
        List<RestaurantVoteRequest> restaurantVoteRequests = List.of();

        // act
        RestaurantVoteDTO result = votingService.selectTopVoted(restaurantVoteRequests);

        // assert
        assertThat(result).isNull();
    }

    @Test
    public void shouldReturnFirstWhenVotesAndRatingsAreEqual() {
        // arrange
        List<RestaurantVoteRequest> restaurantVoteRequests = List.of(
                RestaurantVoteRequest.builder().restaurantId("r1").numberOfVotes(3L).rating(4.5).build(),
                RestaurantVoteRequest.builder().restaurantId("r2").numberOfVotes(3L).rating(4.5).build(),
                RestaurantVoteRequest.builder().restaurantId("r3").numberOfVotes(3L).rating(4.5).build()
        );

        // act
        RestaurantVoteDTO result = votingService.selectTopVoted(restaurantVoteRequests);

        // assert
        assertThat(result).isNotNull();
        assertThat(result.getRestaurantId()).isEqualTo("r1");
    }

    @Test
    public void shouldHandleNullRatingsByTreatingThemAsLowest() {
        // arrange
        List<RestaurantVoteRequest> restaurantVoteRequests = List.of(
                RestaurantVoteRequest.builder().restaurantId("r1").numberOfVotes(5L).rating(null).build(),
                RestaurantVoteRequest.builder().restaurantId("r2").numberOfVotes(5L).rating(4.2).build(),
                RestaurantVoteRequest.builder().restaurantId("r3").numberOfVotes(5L).rating(4.0).build()
        );

        // act
        RestaurantVoteDTO result = votingService.selectTopVoted(restaurantVoteRequests);

        // assert
        assertThat(result).isNotNull();
        assertThat(result.getRestaurantId()).isEqualTo("r2");
        assertThat(result.getRating()).isEqualTo(4.2);
    }

    @Test
    public void shouldPickHighestVotesEvenIfRatingIsLower() {
        // arrange
        List<RestaurantVoteRequest> restaurantVoteRequests = List.of(
                RestaurantVoteRequest.builder().restaurantId("r1").numberOfVotes(10L).rating(2.5).build(),
                RestaurantVoteRequest.builder().restaurantId("r2").numberOfVotes(9L).rating(5.0).build()
        );

        // act
        RestaurantVoteDTO result = votingService.selectTopVoted(restaurantVoteRequests);

        // assert
        assertThat(result).isNotNull();
        assertThat(result.getRestaurantId()).isEqualTo("r1");
    }
}