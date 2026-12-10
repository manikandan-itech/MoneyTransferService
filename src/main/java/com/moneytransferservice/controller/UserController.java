package com.moneytransferservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.moneytransferservice.entity.User;
import com.moneytransferservice.model.UserDTO;
import com.moneytransferservice.service.UserService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {
	
	private final UserService userService;
	
	@PostMapping("/create")
	@ResponseStatus(HttpStatus.CREATED)
	public UserDTO createUser(@RequestBody UserDTO userDTO) {
		return getUserDetails(userService.create(userDTO.userName()));
	}
	
	private UserDTO getUserDetails(User user) {
		return UserDTO.builder()
				.userId(user.getUserId())
				.userName(user.getUserName())
				.build();
	}

}
