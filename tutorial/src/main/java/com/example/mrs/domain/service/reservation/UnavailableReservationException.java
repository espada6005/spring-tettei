package com.example.mrs.domain.service.reservation;

public class UnavailableReservationException extends RuntimeException {

	public UnavailableReservationException(String message) {
		super(message);
	}

}
