package com.example.mrs.domain.service.room;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.mrs.domain.model.MeetingRoom;
import com.example.mrs.domain.model.ReservableRoom;
import com.example.mrs.domain.repository.room.MeetingRoomRepository;
import com.example.mrs.domain.repository.room.ReservableRoomRepository;

@Service
@Transactional
public class RoomService {

	private final ReservableRoomRepository reservableRoomRepository;

	private final MeetingRoomRepository meetingRoomRepository;

	public RoomService(ReservableRoomRepository reservableRoomRepository,
			MeetingRoomRepository meetingRoomRepository) {
		this.reservableRoomRepository = reservableRoomRepository;
		this.meetingRoomRepository = meetingRoomRepository;
	}

	public List<ReservableRoom> findReservableRooms(LocalDate date) {
		return reservableRoomRepository.findByReservableRoomId_ReservedDateOrderByReservableRoomId_RoomIdAsc(date);
	}

	public MeetingRoom findMeetingRoom(Integer roomId) {
		MeetingRoom meetingRoom = meetingRoomRepository.findById(roomId).orElse(null);
		if (meetingRoom == null) {
			System.out.println("=== metting room not found ===");
		}
		return meetingRoom;
	}

}
