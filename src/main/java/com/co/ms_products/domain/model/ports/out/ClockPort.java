package com.co.ms_products.domain.model.ports.out;

import java.time.LocalDate;

public interface ClockPort {
    LocalDate today();
}
