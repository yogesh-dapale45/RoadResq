package com.roadresq.provider.client;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.exception.ResourceNotFoundException;
import com.roadresq.provider.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class UserClientImpl implements IUserClient {

	@Autowired
	private RestTemplate restTemplate;

	@Value("${remote-services.user-url}")
	private String userUrl;

	@Override
	public UserProfileDto getMyProviderProfile() {
		log.info("UserClientImpl : Inside getMyProviderProfile()");
		try {
			ResponseEntity<ApiResponse<UserProfileDto>> response = restTemplate.exchange(
					userUrl + "/api/users/me",
					HttpMethod.GET,
					null,
					new ParameterizedTypeReference<ApiResponse<UserProfileDto>>() {});

			ApiResponse<UserProfileDto> body = response.getBody();
			if (body == null || body.getData() == null) {
				throw new ResourceNotFoundException("Provider account not found");
			}
			return body.getData();
		} catch (HttpClientErrorException.NotFound e) {
			throw new ResourceNotFoundException("Provider account not found");
		} catch (RestClientException | IllegalStateException e) {
			log.error("User service call failed", e);
			throw new ServiceUnavailableException("User service is temporarily unavailable. Please try again");
		}
	}
}
