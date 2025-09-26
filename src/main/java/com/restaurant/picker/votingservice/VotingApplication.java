package com.restaurant.picker.votingservice;

import com.restaurant.picker.votingservice.model.RestaurantVoteDTO;
import com.restaurant.picker.votingservice.model.RestaurantVoteRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;

@SpringBootApplication
public class VotingApplication {

    @Value("${voting.topicName}")
    private String topicName;

    public static void main(String[] args) {
        SpringApplication.run(VotingApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(KafkaTemplate<String, RestaurantVoteDTO> kafkaTemplate) {
        return args -> {
//            kafkaTemplate.send(topicName, RestaurantVoteDTO.builder().restaurantId("some-restaurant5432").numberOfVotes(1234L).build());
        };
    }

}
