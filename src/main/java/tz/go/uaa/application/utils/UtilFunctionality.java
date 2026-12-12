package tz.go.uaa.application.utils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class UtilFunctionality {

	private static final SecureRandom RANDOM = new SecureRandom();
	/**
	 * 12-bit sequence counter for same-millisecond generation.
	 */
	private static final AtomicInteger SEQUENCE = new AtomicInteger(
			RANDOM.nextInt(0x0FFF)
	);
	private static volatile long lastTimestamp = -1L;


	/**
	 * Generates RFC 9562 UUID Version 7.
	 */
	public static UUID UUIDv7Generate() {
		long timestamp = Instant.now().toEpochMilli();
		int sequence;

		synchronized (UtilFunctionality.class) {

			if (timestamp == lastTimestamp) {

				sequence = SEQUENCE.incrementAndGet() & 0x0FFF;

				/*
				 * Sequence overflow inside same millisecond.
				 * Wait for next millisecond.
				 */
				if (sequence == 0) {
					do {
						timestamp = Instant.now().toEpochMilli();
					} while (timestamp == lastTimestamp);
				}

			} else {

				SEQUENCE.set(RANDOM.nextInt(0x0FFF));

				sequence = SEQUENCE.get();

				lastTimestamp = timestamp;
			}
		}

		/*
		 * UUIDv7 layout:
		 *
		 * 48 bits  unix_ts_ms
		 * 4  bits  version
		 * 12 bits  rand_a
		 * 2  bits  variant
		 * 62 bits  rand_b
		 */

		long mostSignificantBits = 0L;

		// 48-bit timestamp
		mostSignificantBits |= (timestamp & 0xFFFFFFFFFFFFL) << 16;

		// Version 7
		mostSignificantBits |= 0x7000L;

		// 12-bit sequence/random
		mostSignificantBits |= (sequence & 0x0FFFL);

		long leastSignificantBits = RANDOM.nextLong();

		// Clear variant bits
		leastSignificantBits &= 0x3FFFFFFFFFFFFFFFL;

		// Set RFC 4122 variant
		leastSignificantBits |= 0x8000000000000000L;

        return new UUID(mostSignificantBits, leastSignificantBits);
	}

	public static String getClientIpAddress(HttpServletRequest request) {
		String ipAddress = request.getHeader("X-Forwarded-For");

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress))
			ipAddress = request.getHeader("Proxy-Client-IP");

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress))
			ipAddress = request.getHeader("WL-Proxy-Client-IP");

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress))
			ipAddress = request.getHeader("X-Real-IP");

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress))
			ipAddress = request.getRemoteAddr();

		if (ipAddress.contains("0:0:0:0:0:0"))
			ipAddress = "127.0.0.1";

		// X-Forwarded-For can sometimes return a comma-separated list of IPs
		// In such cases, the first IP in the list is usually the client's original IP.
		if (ipAddress.contains(","))
			ipAddress = ipAddress.split(",")[0].trim();

		return ipAddress;
	}
}