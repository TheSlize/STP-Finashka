package ru.circus.dto;

import java.util.List;

public record Statistics(long users, long artists, long acts, long performances,
                         String paymentWait, String performanceWait,
                         List<Bar> roles, List<Bar> dailyBookings, List<Bar> occupancy) {
}
