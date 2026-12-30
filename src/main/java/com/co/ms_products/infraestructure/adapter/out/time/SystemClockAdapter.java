package com.co.ms_products.infraestructure.adapter.out.time;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.co.ms_products.domain.model.ports.out.ClockPort;

@Component
public class SystemClockAdapter implements ClockPort {

    @Override
    public LocalDate today() {
        return LocalDate.now();
    }
}
