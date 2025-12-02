package com.example.mrs.app.login;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

	@GetMapping("loginForm")
	public String loginForm(HttpServletRequest request, Model model) {
		HttpSession session = request.getSession(false);

		if (session != null &&
				session.getAttribute("username") != null &&
				session.getAttribute("password") != null) {
			model.addAttribute("username", session.getAttribute("username"));
			model.addAttribute("password", session.getAttribute("password"));
			session.invalidate();
		}

		return "login/loginForm";
	}

}
