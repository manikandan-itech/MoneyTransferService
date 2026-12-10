package com.moneytransferservice.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.moneytransferservice.model.AccountCurrency;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "accounts")
public class Account {
	
	@Id
	@GeneratedValue
	@Column(name = "account_id")
	private Long accountId;
	
	@Column(nullable = false)
	private String accountName;
	
	@Column(nullable = false, unique = true)
	private String accountNumber;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AccountCurrency accountCurrency;
	
	@Column(nullable = false)
	private Double balance = 0.0;
	
	@Column(nullable = false)
	private Boolean isActive = true;
	
	@CreationTimestamp
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	private LocalDateTime updatedAt;

	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

}
