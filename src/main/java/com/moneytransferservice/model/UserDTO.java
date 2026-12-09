package com.moneytransferservice.model;

import java.util.UUID;

import lombok.Builder;

@Builder
public record UserDTO(
		String userName,
		UUID userId
) {

}
