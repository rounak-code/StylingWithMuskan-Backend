package com.ecom.repository;

import com.ecom.model.Recharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RechargeRepository extends JpaRepository<Recharge, Integer> {
    Optional<Recharge> findByOrderId(String orderId);
}

