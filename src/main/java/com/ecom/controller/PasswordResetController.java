package com.ecom.controller;

import java.io.UnsupportedEncodingException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import com.ecom.model.UserDtls;
import com.ecom.service.UserService;
import com.ecom.util.CommonUtil;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    @Autowired
    private UserService userService;

    @Autowired
    private CommonUtil commonUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Forgot Password: Generate reset token and send email.
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<String> processForgotPassword(@RequestParam String email, HttpServletRequest request)
            throws UnsupportedEncodingException, MessagingException {

        UserDtls userByEmail = userService.getUserByEmail(email);

        if (ObjectUtils.isEmpty(userByEmail)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No account found with the provided email.");
        }

        String resetToken = UUID.randomUUID().toString();
        userService.updateUserResetToken(email, resetToken);

        String url = CommonUtil.generateUrl(request) + "/reset-password?token=" + resetToken;

        boolean emailSent = commonUtil.sendMail(url, email);

        if (emailSent) {
            return ResponseEntity.ok("Password reset link has been sent to your email.");
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send email. Please try again later.");
        }
    }

    /**
     * Validate Reset Token
     */
    @GetMapping("/reset-password")
    public ResponseEntity<String> validateResetToken(@RequestParam String token) {

        UserDtls userByToken = userService.getUserByToken(token);

        if (userByToken == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid or expired reset token.");
        }

        return ResponseEntity.ok("Token is valid.");
    }

    /**
     * Reset Password
     */
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestParam String token, @RequestParam String password) {

        UserDtls userByToken = userService.getUserByToken(token);

        if (userByToken == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid or expired reset token.");
        }

        userByToken.setPassword(passwordEncoder.encode(password));
        userByToken.setResetToken(null);
        userService.updateUser(userByToken);

        return ResponseEntity.ok("Password has been successfully reset.");
    }
}
