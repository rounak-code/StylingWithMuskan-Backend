package com.ecom.service;

import com.ecom.model.TimeSlotDTO;

import java.time.LocalDate;
import java.util.List;

public interface TimeSlotService {
    List<TimeSlotDTO> getAvailableSlots(LocalDate date);
    TimeSlotDTO saveTimeSlot(TimeSlotDTO timeSlot);
    List<TimeSlotDTO> getAllSlots();
}
