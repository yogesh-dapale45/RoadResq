package com.roadresq.provider.client;

import com.roadresq.provider.common.ApiResponse;
import com.roadresq.provider.exception.ResourceNotFoundException;
import com.roadresq.provider.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RequestClientImpl implements IRequestClient {

	private static final List<String> ACTIVE_JOB_STATUSES = List.of("ASSIGNED", "ON_THE_WAY", "IN_PROGRESS");

	@Autowired
	private RestTemplate restTemplate;

	@Value("${remote-services.request-url}")
	private String requestUrl;

	@Override
	public JobDto getMyActiveJob() {
		log.info("RequestClientImpl : Inside getMyActiveJob()");
		try {
			ResponseEntity<ApiResponse<List<JobDto>>> response = restTemplate.exchange(
					requestUrl + "/api/requests/getMyJobs",
					HttpMethod.POST,
					new HttpEntity<>(Map.of()),
					new ParameterizedTypeReference<ApiResponse<List<JobDto>>>() {});

			ApiResponse<List<JobDto>> body = response.getBody();
			if (body == null || body.getData() == null) {
				return null;
			}
			return body.getData().stream()
					.filter(job -> ACTIVE_JOB_STATUSES.contains(job.getStatus()))
					.findFirst()
					.orElse(null);
		} catch (RestClientException | IllegalStateException e) {
			log.error("Request service call failed", e);
			throw new ServiceUnavailableException("Request service is temporarily unavailable. Please try again");
		}
	}

	@Override
	public JobDto getRequestAsCustomer(Long requestId, String bearerToken) {
		log.info("RequestClientImpl : Inside getRequestAsCustomer()");
		try {
			HttpHeaders headers = new HttpHeaders();
			if (bearerToken != null) {
				headers.setBearerAuth(bearerToken);
			}
			ResponseEntity<ApiResponse<JobDto>> response = restTemplate.exchange(
					requestUrl + "/api/requests/getRequest",
					HttpMethod.POST,
					new HttpEntity<>(Map.of("id", requestId), headers),
					new ParameterizedTypeReference<ApiResponse<JobDto>>() {});

			ApiResponse<JobDto> body = response.getBody();
			if (body == null || body.getData() == null) {
				throw new ResourceNotFoundException("Request not found");
			}
			return body.getData();
		} catch (HttpClientErrorException.NotFound e) {
			throw new ResourceNotFoundException("Request not found");
		} catch (RestClientException | IllegalStateException e) {
			log.error("Request service call failed", e);
			throw new ServiceUnavailableException("Request service is temporarily unavailable. Please try again");
		}
	}

	@Override
	public Set<Long> getBusyProviderIds(Collection<Long> providerUserIds) {
		log.info("RequestClientImpl : Inside getBusyProviderIds()");
		if (providerUserIds.isEmpty()) {
			return Set.of();
		}
		try {
			ResponseEntity<ApiResponse<List<Long>>> response = restTemplate.exchange(
					requestUrl + "/api/requests/getBusyProviders",
					HttpMethod.POST,
					new HttpEntity<>(Map.of("providerIds", providerUserIds)),   // "providerIds" is the name service-request expects
					new ParameterizedTypeReference<ApiResponse<List<Long>>>() {});

			ApiResponse<List<Long>> body = response.getBody();
			return (body == null || body.getData() == null) ? Set.of() : new HashSet<>(body.getData());
		} catch (RestClientException | IllegalStateException e) {
			log.error("Request service call failed", e);
			throw new ServiceUnavailableException("Request service is temporarily unavailable. Please try again");
		}
	}

	@Override
	public Map<Long, ProviderRatingDto> getProviderRatings(Collection<Long> providerUserIds) {
		log.info("RequestClientImpl : Inside getProviderRatings()");
		if (providerUserIds.isEmpty()) {
			return Map.of();
		}
		try {
			ResponseEntity<ApiResponse<List<ProviderRatingDto>>> response = restTemplate.exchange(
					requestUrl + "/api/requests/getProviderRatings",
					HttpMethod.POST,
					new HttpEntity<>(Map.of("providerIds", providerUserIds)),
					new ParameterizedTypeReference<ApiResponse<List<ProviderRatingDto>>>() {});

			ApiResponse<List<ProviderRatingDto>> body = response.getBody();
			if (body == null || body.getData() == null) {
				return Map.of();
			}
			return body.getData().stream().collect(Collectors.toMap(ProviderRatingDto::getProviderId, rating -> rating));
		} catch (RestClientException | IllegalStateException e) {
			log.error("Request service call failed", e);
			throw new ServiceUnavailableException("Request service is temporarily unavailable. Please try again");
		}
	}

	@Override
	public ProviderReviewsDto getProviderReviews(Long providerUserId, int limit) {
		log.info("RequestClientImpl : Inside getProviderReviews()");
		try {
			ResponseEntity<ApiResponse<ProviderReviewsDto>> response = restTemplate.exchange(
					requestUrl + "/api/requests/getProviderReviews",
					HttpMethod.POST,
					new HttpEntity<>(Map.of("providerId", providerUserId, "limit", limit)),
					new ParameterizedTypeReference<ApiResponse<ProviderReviewsDto>>() {});

			ApiResponse<ProviderReviewsDto> body = response.getBody();
			return (body == null) ? null : body.getData();
		} catch (RestClientException | IllegalStateException e) {
			log.error("Request service call failed", e);
			throw new ServiceUnavailableException("Request service is temporarily unavailable. Please try again");
		}
	}
}
