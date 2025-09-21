package com.ecom.mobile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.Optional;
import jakarta.servlet.http.HttpServletRequest;

// Your User Entity and Repository
import com.ecom.model.UserDtls;  // Replace `com.example` with your package name
import com.ecom.mobile.UserRepository1; // Replace `com.example` with your package name

// JWT utility for token validation and extraction
import com.ecom.mobile.JwtUtil; 


@Service
public class AuthService {

    @Autowired
    private UserRepository1 userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    public UserDtls getAuthenticatedUser(HttpServletRequest request) throws UnauthorizedException {
        String token = extractToken(request);
        if (token != null && jwtUtil.validateToken(token)) {
            String mobileNumber = jwtUtil.extractMobileNumber(token);
            return userRepository.findByMobileNumber(mobileNumber)
                                 .orElseThrow(() -> new UnauthorizedException("User not found"));
        }
        throw new UnauthorizedException("Invalid or missing token");
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);  // Remove "Bearer " prefix
        }
        return null;
    }
}

