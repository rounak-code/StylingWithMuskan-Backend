package com.ecom.service.impl;

import com.ecom.model.TimeSlotDTO;
import com.ecom.repository.TimeSlotRepository;
import com.ecom.service.TimeSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TimeSlotServiceImpl implements TimeSlotService {

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    @Override
    public List<TimeSlotDTO> getAvailableSlots(LocalDate date) {
        // Fetch all time slots for the given date
        return timeSlotRepository.findByDate(date);
    }

    @Override
    public TimeSlotDTO saveTimeSlot(TimeSlotDTO timeSlot) {
        // Save a time slot to the database
        return timeSlotRepository.save(timeSlot);
    }

    @Override
    public List<TimeSlotDTO> getAllSlots() {
        // Get all time slots from the database
        return timeSlotRepository.findAll();
    }
}
