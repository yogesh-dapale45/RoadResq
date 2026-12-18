package com.roadresq.servicerequest.client;

import com.roadresq.servicerequest.common.ApiResponse;
import com.roadresq.servicerequest.exception.ResourceNotFoundException;
import com.roadresq.servicerequest.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class ProviderClientImpl implements IProviderClient {

	@Autowired
	private RestTemplate restTemplate;

	@Value("${remote-services.provider-url}")
	private String providerUrl;

	@Override
	public ProviderProfileDto getMyProfile() {
		log.info("ProviderClientImpl : Inside getMyProfile()");
		try {
			ResponseEntity<ApiResponse<ProviderProfileDto>> response = restTemplate.exchange(
					providerUrl + "/api/provider/getMyProfile",
					HttpMethod.GET,
					null,
					new ParameterizedTypeReference<ApiResponse<ProviderProfileDto>>() {});

			ApiResponse<ProviderProfileDto> body = response.getBody();
			if (body == null || body.getData() == null) {
				throw new ResourceNotFoundException("Provider profile not found");
			}
			return body.getData();
		} catch (RestClientException | IllegalStateException e) {
			// RestClientException: connection refused, timeout, 401/403/5xx ...
			// IllegalStateException: no provider-service instance registered in Eureka
			log.error("Provider service call failed", e);
			throw new ServiceUnavailableException("Provider service is temporarily unavailable. Please try again");
		}
	}
}
