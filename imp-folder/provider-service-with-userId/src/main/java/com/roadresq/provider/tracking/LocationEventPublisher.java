package com.roadresq.provider.tracking;

import com.roadresq.provider.dto.LocationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Puts a location event on the Kafka topic. The provider's id is the key, so one provider's points stay in order. */
@Slf4j
@Component
public class LocationEventPublisher {

	@Autowired
	private KafkaTemplate<String, LocationEvent> kafkaTemplate;

	@Value("${tracking.topic}")
	private String topic;

	public void publish(LocationEvent event) {
		kafkaTemplate.send(topic, String.valueOf(event.getProviderId()), event)
				.whenComplete((result, error) -> {
					if (error != null) {
						log.warn("Kafka did not accept the location event: {}", error.getMessage());
					}
				});
	}
}
