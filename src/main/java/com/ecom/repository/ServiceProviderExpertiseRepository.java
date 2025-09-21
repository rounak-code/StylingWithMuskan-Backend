package com.ecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.ecom.model.ServiceProviderExpertise;

public interface ServiceProviderExpertiseRepository extends JpaRepository<ServiceProviderExpertise, Long> {
    
    List<ServiceProviderExpertise> findByCategory(String category);
}

