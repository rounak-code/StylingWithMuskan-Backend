package com.ecom.mobile;


import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.model.UserDtls;

import java.util.Optional;

public interface UserRepository1 extends JpaRepository<UserDtls, Integer> {
    Optional<UserDtls> findByMobileNumber(String mobileNumber);

	public int countByRole(String role);

	Optional<UserDtls> findByEmail(String identifier);

	boolean existsByEmail(String email);
    boolean existsByMobileNumber(String mobileNumber);

	
}

