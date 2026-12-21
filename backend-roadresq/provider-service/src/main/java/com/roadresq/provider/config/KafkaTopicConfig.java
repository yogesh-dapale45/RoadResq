package com.roadresq.provider.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

	@Value("${tracking.topic}")
	private String topic;

	/** Created at start-up if it does not exist yet (and if Kafka is running). */
	@Bean
	public NewTopic providerLocationsTopic() {
		return TopicBuilder.name(topic).partitions(1).replicas(1).build();
	}
}
