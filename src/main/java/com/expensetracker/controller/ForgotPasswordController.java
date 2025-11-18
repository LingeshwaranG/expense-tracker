package com.expensetracker.controller;

import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Random;

@Controller
public class ForgotPasswordController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // STEP 1: Forgot Password Page
    @GetMapping("/forgot_password")
    public String showForgotPasswordPage() {
        return "forgot_password";
    }

    // STEP 2: Send OTP using USERNAME
    @PostMapping("/send_otp")
    public String sendOtp(@RequestParam String username, Model model) {

        User user = userRepository.findByUsername(username);

        if (user == null) {
            model.addAttribute("error", "Username not found!");
            return "forgot_password";
        }

        // Extract email
        String email = user.getEmail();

        if (email == null || email.trim().isEmpty()) {
            model.addAttribute("error", "This user has no email registered!");
            return "forgot_password";
        }

        // Generate OTP
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);

        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        userRepository.save(user);

        // Email sending
        emailService.sendOtp(email, otp);

        // Mask email (first 2 chars + **** + last 2)
        model.addAttribute("maskedEmail", maskEmail(email));
        model.addAttribute("username", username);

        return "verify_otp";
    }

    // STEP 3: Verify OTP
    @PostMapping("/verify_otp")
    public String verifyOtp(@RequestParam String username,
                            @RequestParam String otp,
                            Model model) {

        User user = userRepository.findByUsername(username);

        if (user == null) {
            model.addAttribute("error", "User not found!");
            model.addAttribute("username", username);
            return "verify_otp";
        }

        if (user.getOtp() == null || !user.getOtp().equals(otp)) {
            model.addAttribute("error", "Invalid OTP!");
            model.addAttribute("username", username);
            return "verify_otp";
        }

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            model.addAttribute("error", "OTP expired!");
            model.addAttribute("username", username);
            return "verify_otp";
        }

        model.addAttribute("username", username);
        return "reset_password";
    }

    // STEP 4: Reset Password
    @PostMapping("/reset_password")
    public String resetPassword(@RequestParam String username,
                                @RequestParam String password,
                                Model model) {

        User user = userRepository.findByUsername(username);

        if (user == null) {
            model.addAttribute("error", "User not found!");
            model.addAttribute("username", username);
            return "reset_password";
        }

        user.setPassword(passwordEncoder.encode(password));
        user.setOtp(null);
        user.setOtpExpiry(null);
        userRepository.save(user);

        return "redirect:/login?resetSuccess=true";
    }

    // UTIL: mask email
    private String maskEmail(String email) {
        int atIndex = email.indexOf("@");
        if (atIndex <= 4) {
            return "****@****";
        }

        String first2 = email.substring(0, 2);
        String last2 = email.substring(atIndex - 2, atIndex);
        String domain = email.substring(atIndex);

        return first2 + "****" + last2 + domain;
    }
}
