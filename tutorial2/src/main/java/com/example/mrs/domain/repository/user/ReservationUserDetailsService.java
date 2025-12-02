package com.example.mrs.domain.repository.user;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.mrs.domain.model.User;
import com.example.mrs.domain.service.user.ReservationUserDetails;

@Service
public class ReservationUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public ReservationUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findById(username)
				.orElseThrow(() -> new UsernameNotFoundException(username + " is not found."));

		return new ReservationUserDetails(user);
	}

}
