package com.roadresq.servicerequest.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

	/**
	 * @LoadBalanced lets us call other services by their Eureka name,
	 * e.g. restTemplate.exchange("http://catalogue-service/api/services/getService", ...)
	 */
	@Bean
	@LoadBalanced
	public RestTemplate restTemplate() {
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(2000);   // ms
		factory.setReadTimeout(5000);      // ms

		RestTemplate restTemplate = new RestTemplate(factory);
		restTemplate.getInterceptors().add(new AuthorizationForwardingInterceptor());
		return restTemplate;
	}
}
