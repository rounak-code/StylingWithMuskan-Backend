package com.ecom.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Date;

import com.ecom.model.UserDtls;

public interface UserRepository extends JpaRepository<UserDtls, Integer> {

	public UserDtls findByEmail(String email);

	public List<UserDtls> findByRole(String role);

	public UserDtls findByResetToken(String token);
	
	@Query("SELECT u FROM UserDtls u WHERE u.role = 'ROLE_SERVICEPROVIDER' AND u.isEnable = true")
	public List<UserDtls> findAllAvailableServiceProviders();

	public int countByRole(String role);
	
	@Query("SELECT u FROM UserDtls u WHERE u.role = 'ROLE_SERVICEPROVIDER' AND u.isEnable = true")
	List<UserDtls> findAvailableProviders(@Param("date") Date date, @Param("time") String time);

	
}
