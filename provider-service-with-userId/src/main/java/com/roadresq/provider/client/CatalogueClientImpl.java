package com.roadresq.provider.client;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Service
public class CatalogueClientImpl implements ICatalogueClient {

	@Autowired
	private RestTemplate restTemplate;

	@Value("${remote-services.catalogue-url}")
	private String catalogueUrl;

	@Override
	public List<ServiceTypeDto> getActiveServices() {
		log.info("CatalogueClientImpl : Inside getActiveServices()");
		try {
			ResponseEntity<ApiResponse<List<ServiceTypeDto>>> response = restTemplate.exchange(
					catalogueUrl + "/api/services/getServices",
					HttpMethod.POST,
					new HttpEntity<>(new ServiceFilterDto()),   // no vehicle type = all active services
					new ParameterizedTypeReference<ApiResponse<List<ServiceTypeDto>>>() {});

			ApiResponse<List<ServiceTypeDto>> body = response.getBody();
			return (body == null || body.getData() == null) ? List.of() : body.getData();
		} catch (RestClientException | IllegalStateException e) {
			// RestClientException: connection refused, timeout, 401/403/5xx ...
			// IllegalStateException: no catalogue-service instance registered in Eureka
			log.error("Catalogue service call failed", e);
			throw new ServiceUnavailableException("Service catalogue is temporarily unavailable. Please try again");
		}
	}
}
