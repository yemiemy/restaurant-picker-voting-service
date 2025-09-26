package com.restaurant.picker.votingservice.rest;

import com.restaurant.picker.votingservice.model.RestaurantVoteDTO;
import com.restaurant.picker.votingservice.model.RestaurantVoteRequest;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@EmbeddedKafka(partitions = 1, topics = { "voting-test" })
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class VotingControllerTest {

    @Container
    static final KafkaContainer kafka = new KafkaContainer("apache/kafka-native:3.8.0");

    @Autowired
    private KafkaTemplate<String, RestaurantVoteDTO> kafkaTemplate;


    @Autowired
    private ConsumerFactory<String, RestaurantVoteDTO> consumerFactory;

    @Autowired
    private VotingController votingController;

    @Value("${voting.topicName}")
    private String topicName;

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @BeforeEach
    void setUp() {
        kafkaTemplate.setConsumerFactory(consumerFactory);
    }

    @Test
    public void testSearchRestaurants_Success() {
        // arrange
        List<RestaurantVoteRequest> restaurantVoteRequests = List.of(
                RestaurantVoteRequest.builder().restaurantId("some-restaurant1").numberOfVotes(2L).rating(4.6).build(),
                RestaurantVoteRequest.builder().restaurantId("some-restaurant2").numberOfVotes(2L).rating(4.1).build(),
                RestaurantVoteRequest.builder().restaurantId("some-restaurant3").numberOfVotes(2L).rating(4.0).build(),
                RestaurantVoteRequest.builder().restaurantId("some-restaurant4").numberOfVotes(2L).rating(4.5).build()
        );

        // act
        RestaurantVoteDTO response = votingController.voteRestaurants(restaurantVoteRequests).getBody();

        // assert
        assertThat(response).isNotNull();
        assertThat(response.getRestaurantId()).isEqualTo("some-restaurant1");

        ConsumerRecord<String, RestaurantVoteDTO> consumerRecord =
                kafkaTemplate.receive(topicName, 0, 0);
        assertThat(consumerRecord).isNotNull();
        assertThat(consumerRecord.value()).isNotNull();
        assertThat(consumerRecord.value().getRestaurantId()).isEqualTo("some-restaurant1");
    }

    @Test
    public void testSearchRestaurants_NoMessageSentToKafka() {
        // arrange
        List<RestaurantVoteRequest> restaurantVoteRequests = List.of();

        // act
        RestaurantVoteDTO response = votingController.voteRestaurants(restaurantVoteRequests).getBody();

        // assert
        assertThat(response).isNull();

        ConsumerRecord<String, RestaurantVoteDTO> consumerRecord =
                kafkaTemplate.receive(topicName, 0, 1);
        assertThat(consumerRecord).isNull();
    }
}