package com.roadresq.provider.tracking;

import com.roadresq.provider.dto.LocationEvent;
import com.roadresq.provider.dto.ProviderLocationDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Reads location events from Kafka and pushes each one to the customer who is watching that request.
 *
 * Every running copy of this service uses its OWN consumer group (random id), so every copy sees every
 * event and can push to the browsers connected to it. (With one shared group, only one copy would get
 * each event and customers connected to the others would see nothing.)
 */
@Slf4j
@Component
public class LocationEventConsumer {

	@Autowired
	private SimpMessagingTemplate messagingTemplate;

	@Autowired
	private LatestLocationStore latestLocationStore;

	@KafkaListener(topics = "${tracking.topic}", groupId = "provider-tracking-${random.uuid}")
	public void onLocationEvent(LocationEvent event) {
		if (event.getRequestId() == null) {
			return;   // the provider has no job, nobody is watching
		}
		ProviderLocationDto location = new ProviderLocationDto(
				event.getRequestId(), event.getProviderId(), event.getLatitude(), event.getLongitude(), event.getTimestamp());

		latestLocationStore.put(location);
		messagingTemplate.convertAndSend("/topic/request/" + event.getRequestId() + "/location", location);
	}
}
