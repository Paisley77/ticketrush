package com.ticketrush.service;

import com.ticketrush.domain.*;

public interface ReservationService {
    ReservationId reserve(ReservationRequest request);
}
