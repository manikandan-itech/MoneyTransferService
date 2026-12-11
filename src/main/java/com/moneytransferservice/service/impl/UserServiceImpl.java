package com.moneytransferservice.service.impl;

import com.moneytransferservice.repository.UserRepository;
import org.springframework.stereotype.Service;

import com.moneytransferservice.entity.User;
import com.moneytransferservice.service.UserService;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService{
	
	private final UserRepository userRepository;

	@Override
	@Transactional
	public User create(String name) {
		if(userRepository.existsByUserNameIgnoreCase(name!=null?name.trim(): name)) {
			throw new IllegalArgumentException("User already exists");
		}
		return userRepository.save(User.builder().userName(name).build());
	}

}
