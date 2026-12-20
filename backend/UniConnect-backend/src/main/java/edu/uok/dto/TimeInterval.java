package edu.uok.dto;

import java.time.LocalTime;

/**
 * Contiguous free time interval within a day.
 */
public record TimeInterval(LocalTime start, LocalTime end) {
}
