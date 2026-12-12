package tz.go.uaa.application.uaa.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDateTime;


@Controller
@Slf4j
public class CustomLoginController {

    @GetMapping("/authenticate")
    public String getLoginPage() {
        return "loginpage";
    }

    @PostMapping("/authenticate")
    public String loginFailed() {
		try {
            log.info("Redirecting Failure to login {}", LocalDateTime.now());
            return "redirect:/authenticate?error=invalid credentials";
		} catch (Exception e) {
            return "redirect:/authenticate?error=" + e.getLocalizedMessage();
		}
    }

}
