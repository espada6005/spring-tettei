package com.example.mrs.app.reservation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.mrs.domain.model.MeetingRoom;
import com.example.mrs.domain.model.ReservableRoom;
import com.example.mrs.domain.model.ReservableRoomId;
import com.example.mrs.domain.model.Reservation;
import com.example.mrs.domain.service.reservation.AlreadyReservedException;
import com.example.mrs.domain.service.reservation.ReservationService;
import com.example.mrs.domain.service.reservation.UnavailableReservationException;
import com.example.mrs.domain.service.room.RoomService;
import com.example.mrs.domain.service.user.ReservationUserDetails;

@Controller
@RequestMapping("reservations/{date}/{roomId}")
public class ReservationController {

	private RoomService roomService;

	private ReservationService reservationService;

	public ReservationController(RoomService roomService, ReservationService reservationService) {
		this.roomService = roomService;
		this.reservationService = reservationService;
	}

	@ModelAttribute
	public ReservationForm setUpForm() {
		ReservationForm form = new ReservationForm();
		form.setStartTime(LocalTime.of(9, 0));
		form.setEndTime(LocalTime.of(10, 0));

		return form;
	}

	@GetMapping("")
	public String reserveForm(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @PathVariable("date") LocalDate date,
			@PathVariable("roomId") Integer roomId, Model model) {
		MeetingRoom meetingRoom = roomService.findMeetingRoom(roomId);
		ReservableRoomId reservableRoomId = new ReservableRoomId(roomId, date);
		List<Reservation> reservations = reservationService.findReservations(reservableRoomId);
		List<LocalTime> timeList = Stream.iterate(LocalTime.of(0, 0), t -> t.plusMinutes(30))
				.limit(24 * 2)
				.collect(Collectors.toList());

		model.addAttribute("room", meetingRoom);
		model.addAttribute("reservations", reservations);
		model.addAttribute("timeList", timeList);
		//		model.addAttribute("user", dummyUser());

		return "reservation/reserveForm";
	}

	//	@PostMapping("")
	//	public String reserve(@Validated ReservationForm form, BindingResult bindingResult,
	//			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @PathVariable("date") LocalDate date,
	//			@PathVariable("roomId") Integer roomId, Model model) {
	//		if (bindingResult.hasErrors()) {
	//			return reserveForm(date, roomId, model);
	//		}
	//
	//		ReservableRoom reservableRoom = new ReservableRoom(new ReservableRoomId(roomId, date));
	//		Reservation reservation = new Reservation();
	//		reservation.setStartTime(form.getStartTime());
	//		reservation.setEndTime(form.getEndTime());
	//		reservation.setReservableRoom(reservableRoom);
	//		reservation.setUser(dummyUser());
	//
	//		try {
	//			reservationService.reserve(reservation);
	//		} catch (UnavailableReservationException | AlreadyReservedException e) {
	//			model.addAttribute("error", e.getMessage());
	//			return reserveForm(date, roomId, model);
	//		}
	//
	//		return "redirect:/reservations/{date}/{roomId}";
	//	}

	@PostMapping("")
	public String reserve(@Validated ReservationForm form, BindingResult bindingResult,
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @PathVariable("date") LocalDate date,
			@AuthenticationPrincipal ReservationUserDetails userDetails,
			@PathVariable("roomId") Integer roomId, Model model) {
		if (bindingResult.hasErrors()) {
			return reserveForm(date, roomId, model);
		}

		ReservableRoom reservableRoom = new ReservableRoom(new ReservableRoomId(roomId, date));
		Reservation reservation = new Reservation();
		reservation.setStartTime(form.getStartTime());
		reservation.setEndTime(form.getEndTime());
		reservation.setReservableRoom(reservableRoom);
		reservation.setUser(userDetails.getUser());

		try {
			reservationService.reserve(reservation);
		} catch (UnavailableReservationException | AlreadyReservedException e) {
			model.addAttribute("error", e.getMessage());
			return reserveForm(date, roomId, model);
		}

		return "redirect:/reservations/{date}/{roomId}";
	}

	//	@PostMapping(value = "", params = "cancel")
	//	public String cancel(@RequestParam("reservationId") Integer reservationId,
	//			@PathVariable("roomId") Integer roomId,
	//			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @PathVariable("date") LocalDate date,
	//			Model model) {
	//		User user = dummyUser();
	//
	//		try {
	//			reservationService.cancel(reservationId, user);
	//		} catch (IllegalStateException e) {
	//			model.addAttribute("error", e.getMessage());
	//			return reserveForm(date, roomId, model);
	//		}
	//
	//		return "redirect:/reservations/{date}/{roomId}";
	//	}

	@PostMapping(value = "", params = "cancel")
	public String cancel(@AuthenticationPrincipal ReservationUserDetails userDetails,
			@RequestParam("reservationId") Integer reservationId,
			@PathVariable("roomId") Integer roomId,
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @PathVariable("date") LocalDate date,
			Model model) {
		//		User user = userDetails.getUser();

		try {
			//			reservationService.cancel(reservationId, user);
			Reservation reservation = reservationService.findOne(reservationId);
			reservationService.cancel(reservation);
		} catch (AccessDeniedException e) {
			model.addAttribute("error", e.getMessage());
			return reserveForm(date, roomId, model);
		}

		return "redirect:/reservations/{date}/{roomId}";
	}

	//	private User dummyUser() {
	//		User user = new User();
	//		user.setUserId("taro-yamada");
	//		user.setFirstName("太郎");
	//		user.setLastName("山田");
	//		user.setRoleName(RoleName.USER);
	//
	//		return user;
	//	}

}
