package com.bancoparamo.giros;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

	@Bean
	Clock clock(
			@Value("${app.clock.zone}") String zone,
			@Value("${app.clock.fixed-instant:}") String fixedInstant) {
		ZoneId zoneId = ZoneId.of(zone);
		if (fixedInstant == null || fixedInstant.isBlank()) {
			return Clock.system(zoneId);
		}
		Instant instant = OffsetDateTime.parse(fixedInstant).toInstant();
		return Clock.fixed(instant, zoneId);
	}
}
