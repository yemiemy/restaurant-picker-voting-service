package com.restaurant.picker.votingservice.rest;

import com.restaurant.picker.votingservice.model.RestaurantVoteDTO;
import com.restaurant.picker.votingservice.model.RestaurantVoteRequest;
import com.restaurant.picker.votingservice.service.VotingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/api")
@Slf4j
public class VotingController {

    private final VotingService service;
    @Value("${voting.topicName}")
    private String topicName;
    private final KafkaTemplate<String, RestaurantVoteDTO> kafkaTemplate;

    @PostMapping(path = "/vote-restaurants")
    public ResponseEntity<RestaurantVoteDTO> voteRestaurants(@Valid @RequestBody List<RestaurantVoteRequest> request) {
        log.info("Received {} restaurant vote requests.", request.size());
        RestaurantVoteDTO dto = service.selectTopVoted(request);
        if (dto != null) {
            kafkaTemplate.send(topicName, dto);
        }
        log.info("Found a winner from vote: {}", dto);
        return ResponseEntity.ok(dto);
    }
}
