package com.roadresq.servicerequest.client;

import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.exception.ResourceNotFoundException;
import com.roadresq.servicerequest.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class CatalogueClientImpl implements ICatalogueClient {

	@Autowired
	private RestTemplate restTemplate;

	@Value("${remote-services.catalogue-url}")
	private String catalogueUrl;

	@Override
	public ServiceTypeDto getServiceById(Long serviceTypeId) {
		log.info("CatalogueClientImpl : Inside getServiceById()");
		try {
			ResponseEntity<ApiResponse<ServiceTypeDto>> response = restTemplate.exchange(
					catalogueUrl + "/api/services/getService",
					HttpMethod.POST,
					new HttpEntity<>(new ServiceIdDto(serviceTypeId)),
					new ParameterizedTypeReference<ApiResponse<ServiceTypeDto>>() {});

			ApiResponse<ServiceTypeDto> body = response.getBody();
			if (body == null || body.getData() == null) {
				throw new ResourceNotFoundException("Selected service does not exist");
			}
			return body.getData();
		} catch (HttpClientErrorException.NotFound e) {
			throw new ResourceNotFoundException("Selected service does not exist");
		} catch (RestClientException | IllegalStateException e) {
			// RestClientException: connection refused, timeout, 401/403/5xx ...
			// IllegalStateException: no catalogue-service instance registered in Eureka
			log.error("Catalogue service call failed", e);
			throw new ServiceUnavailableException("Service catalogue is temporarily unavailable. Please try again");
		}
	}
}
