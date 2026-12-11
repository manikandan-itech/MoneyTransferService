package com.moneytransferservice.model;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;

@Builder(toBuilder = true)
public record UserDTO(
		@NotBlank
		String userName,
		UUID userId
) {

}
