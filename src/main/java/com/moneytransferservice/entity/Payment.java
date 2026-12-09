package com.moneytransferservice.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Entity
@Builder
@AllArgsConstructor
@Table(name = "users")
public class Payment {
	
	@Id
	@GeneratedValue
	private long transactionId;
	
	@Column(nullable = false)
	private double aount;
	
	@ManyToOne
	private Account fromAccount;
	
	@ManyToOne
	private Account toAccount;
	
	private Double exchangeRate;
	
	@Enumerated(EnumType.STRING)
	private PaymentStatus status;
	
	private String remarks;
	
	@CreationTimestamp
	private LocalDateTime createdAt;


}
