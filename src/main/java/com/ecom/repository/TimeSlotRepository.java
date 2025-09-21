package com.ecom.repository;

import com.ecom.model.TimeSlotDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlotDTO, Long> {
    List<TimeSlotDTO> findByDate(LocalDate date);
}
