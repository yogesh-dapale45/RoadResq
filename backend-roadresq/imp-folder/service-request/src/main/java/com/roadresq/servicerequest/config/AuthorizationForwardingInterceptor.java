package com.roadresq.servicerequest.config;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

/**
 * Copies the Authorization header of the request we are handling onto every call
 * RestTemplate makes, so the other service sees the same logged-in user.
 */
public class AuthorizationForwardingInterceptor implements ClientHttpRequestInterceptor {

	@Override
	public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
			throws IOException {
		if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
			String authorization = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
			if (authorization != null) {
				request.getHeaders().set(HttpHeaders.AUTHORIZATION, authorization);
			}
		}
		return execution.execute(request, body);
	}
}
