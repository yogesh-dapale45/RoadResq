package com.roadresq.provider.config;

import com.roadresq.provider.client.IRequestClient;
import com.roadresq.provider.client.JobDto;
import com.roadresq.provider.exception.ResourceNotFoundException;
import com.roadresq.provider.exception.ServiceUnavailableException;
import com.roadresq.provider.security.AuthPrincipal;
import com.roadresq.provider.security.JwtService;
import com.roadresq.provider.security.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The WebSocket handshake itself is public (a browser cannot add an Authorization header to it),
 * so the checks happen on the STOMP frames:
 *   CONNECT   -> the JWT in the "Authorization" header must be valid
 *   SUBSCRIBE -> only a CUSTOMER, only to /topic/request/{id}/location, and only for their OWN request
 *   SEND      -> never allowed; the server is the only sender
 */
@Slf4j
@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

	private static final String TOKEN_ATTRIBUTE = "token";
	private static final Pattern LOCATION_TOPIC = Pattern.compile("^/topic/request/(\\d+)/location$");

	@Autowired
	private JwtService jwtService;

	@Autowired
	private IRequestClient iRequestClient;

	@Override
	public Message<?> preSend(Message<?> message, MessageChannel channel) {
		StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
		if (accessor == null || accessor.getCommand() == null) {
			return message;
		}

		StompCommand command = accessor.getCommand();
		if (StompCommand.CONNECT.equals(command)) {
			authenticate(accessor);
		} else if (StompCommand.SUBSCRIBE.equals(command)) {
			authorizeSubscription(accessor);
		} else if (StompCommand.SEND.equals(command)) {
			throw new MessagingException("Clients are not allowed to send messages");
		}
		return message;
	}

	private void authenticate(StompHeaderAccessor accessor) {
		String header = accessor.getFirstNativeHeader("Authorization");
		if (header == null || !header.startsWith("Bearer ")) {
			throw new MessagingException("Missing token");
		}
		String token = header.substring(7);
		try {
			Claims claims = jwtService.parse(token);
			Role role = Role.valueOf(claims.get("role", String.class));
			AuthPrincipal principal = new AuthPrincipal(Long.valueOf(claims.getSubject()), role);

			accessor.setUser(new UsernamePasswordAuthenticationToken(
					principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))));

			Map<String, Object> session = accessor.getSessionAttributes();
			if (session != null) {
				session.put(TOKEN_ATTRIBUTE, token);   // needed later to check ownership on SUBSCRIBE
			}
		} catch (JwtException | IllegalArgumentException e) {
			throw new MessagingException("Invalid or expired token");
		}
	}

	private void authorizeSubscription(StompHeaderAccessor accessor) {
		String destination = accessor.getDestination();
		Matcher matcher = (destination == null) ? null : LOCATION_TOPIC.matcher(destination);
		if (matcher == null || !matcher.matches()) {
			throw new MessagingException("Subscription not allowed");
		}

		Principal user = accessor.getUser();
		if (!(user instanceof UsernamePasswordAuthenticationToken authentication)
				|| !(authentication.getPrincipal() instanceof AuthPrincipal principal)
				|| principal.role() != Role.CUSTOMER) {
			throw new MessagingException("Only the customer of a request can follow its provider");
		}

		Map<String, Object> session = accessor.getSessionAttributes();
		String token = (session == null) ? null : (String) session.get(TOKEN_ATTRIBUTE);
		Long requestId = Long.valueOf(matcher.group(1));
		try {
			JobDto request = iRequestClient.getRequestAsCustomer(requestId, token);
			if (request.getProviderUserId() == null) {
				throw new MessagingException("No provider has accepted this request yet");
			}
		} catch (ResourceNotFoundException | ServiceUnavailableException e) {
			throw new MessagingException("You cannot follow this request");
		}
	}
}
