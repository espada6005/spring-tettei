package com.example.mrs.domain.service.reservation;

import java.util.List;
import java.util.Objects;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.mrs.domain.model.ReservableRoom;
import com.example.mrs.domain.model.ReservableRoomId;
import com.example.mrs.domain.model.Reservation;
import com.example.mrs.domain.model.RoleName;
import com.example.mrs.domain.model.User;
import com.example.mrs.domain.repository.reservation.ReservationRepository;
import com.example.mrs.domain.repository.room.ReservableRoomRepository;

@Service
@Transactional
public class ReservationService {

	private final ReservationRepository reservationRepository;

	private final ReservableRoomRepository reservableRoomRepository;

	public ReservationService(ReservationRepository reservationRepository,
			ReservableRoomRepository reservableRoomRepository) {
		this.reservationRepository = reservationRepository;
		this.reservableRoomRepository = reservableRoomRepository;
	}

	public List<Reservation> findReservations(ReservableRoomId reservableRoomId) {
		return reservationRepository
				.findByReservableRoom_ReservableRoomIdOrderByStartTimeAsc(reservableRoomId);
	}

	public Reservation reserve(Reservation reservation) {
		//		ReservableRoomId reservableRoomId = reservation.getReservableRoom().getReservableRoomId();
		//
		//		ReservableRoom reservable = reservableRoomRepository.findById(reservableRoomId).orElse(null);
		//
		//		if (reservable == null) {
		//			throw new UnavailableReservationException("入力の日付・部屋の組み合わせは予約できません。");
		//		}
		//
		//		boolean overlap = reservationRepository
		//				.findByReservableRoom_ReservableRoomIdOrderByStartTimeAsc(reservableRoomId)
		//				.stream()
		//				.anyMatch(x -> x.overlap(reservation));
		//
		//		if (overlap) {
		//			throw new AlreadyReservedException("入力の時間帯はすでに予約済みです。");
		//		}
		//
		//		reservationRepository.save(reservation);
		//
		//		return reservation;

		ReservableRoomId reservableRoomId = reservation.getReservableRoom().getReservableRoomId();

		ReservableRoom reservable = reservableRoomRepository
				.findOneForUpdateByReservableRoomId(reservableRoomId);

		if (reservable == null) {
			throw new UnavailableReservationException("入力の日付・部屋の組み合わせは予約できません。");
		}

		boolean overlap = reservationRepository
				.findByReservableRoom_ReservableRoomIdOrderByStartTimeAsc(reservableRoomId)
				.stream()
				.anyMatch(x -> x.overlap(reservation));

		if (overlap) {
			throw new AlreadyReservedException("入力の時間帯はすでに予約済みです。");
		}

		reservationRepository.save(reservation);

		return reservation;
	}

	public void cancel(Integer reservationId, User requestUser) {
		Reservation reservation = reservationRepository.findById(reservationId).orElse(null);

		if (reservation == null) {
			System.out.println("=== reservation not found ===");
		}

		if (RoleName.ADMIN != requestUser.getRoleName() &&
				!Objects.equals(reservation.getUser().getUserId(), requestUser.getUserId())) {
			throw new AccessDeniedException("要求されたキャンセルは許可できません。");
		}

		reservationRepository.delete(reservation);
	}

	@PreAuthorize("hasRole('ADMIN') or #reservation.user.userId == principal.user.userId")
	public void cancel(@P("reservation") Reservation reservation) {
		reservationRepository.delete(reservation);
	}

	public Reservation findOne(Integer reservationId) {
		Reservation reservation = reservationRepository.findById(reservationId).orElse(null);
		if (reservation == null) {
			System.out.println("=== reservation not found ===");
		}

		return reservation;
	}

}
