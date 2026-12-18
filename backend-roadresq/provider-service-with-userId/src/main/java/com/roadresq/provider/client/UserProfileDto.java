package com.roadresq.provider.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** The part of user-service's provider profile that is copied into provider_profiles. */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileDto {

	private Long userId;
	private String name;
	private String email;
	private String phone;
}
