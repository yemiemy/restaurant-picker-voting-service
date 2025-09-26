package com.restaurant.picker.votingservice.config;

import com.restaurant.picker.votingservice.model.RestaurantVoteDTO;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaListeners {

    @KafkaListener(topics = "voting", groupId = "voting-group")
    void listen(RestaurantVoteDTO restaurantVoteDTO) {
        System.out.println("Received voted restaurant: " + restaurantVoteDTO);
    }
}
