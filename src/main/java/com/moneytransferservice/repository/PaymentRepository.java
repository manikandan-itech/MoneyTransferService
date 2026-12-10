package com.moneytransferservice.repository;

import com.moneytransferservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
    select coalesce(sum(p.amount),0)
    from Payment p 
    where p.fromAccount.accountNumber = :accountNumber
    and p.status = 'SUCCESS'
    and p.createdAt between :start and :end                 
    """)
    Double fetchTodayTotal(String accountNumber, LocalDateTime start, LocalDateTime end);

    @Query("""
    select p
    from Payment p
    where p.fromAccount.user.userId = :userId
     or p.toAccount.user.userId = :userId
    """)
    List<Payment> findPaymentsByUserId(UUID userId);
}
