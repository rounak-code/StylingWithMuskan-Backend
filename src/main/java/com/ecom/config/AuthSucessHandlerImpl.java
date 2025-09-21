package com.ecom.config;

import java.io.IOException;
import java.util.Collection;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Service;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.ecom.model.UserDtls;
import com.ecom.repository.UserRepository;

@Service
public class AuthSucessHandlerImpl implements AuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String fcmToken = request.getParameter("fcmToken");
        String username = authentication.getName();

        UserDtls user = userRepository.findByEmail(username);

        // Check if the request comes from a mobile app by looking for the "Client-Type" header
        String clientType = request.getHeader("Client-Type"); // Expecting "Mobile" for mobile clients

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        Set<String> roles = AuthorityUtils.authorityListToSet(authorities);

        if ("Mobile".equalsIgnoreCase(clientType)) {
            // Mobile client handling with role-based redirection
            if (user != null) {
                user.setFcmToken(fcmToken);
                userRepository.save(user);
            }
            redirectUserBasedOnRole(roles, response, true);
        } else {
        	user.setFcmToken(fcmToken);
            userRepository.save(user);
            System.out.print("hello");
            // Web client handling with role-based redirection
            redirectUserBasedOnRole(roles, response, false);
        }
    }

    private void redirectUserBasedOnRole(Set<String> roles, HttpServletResponse response, boolean isMobile) throws IOException {
        if (roles.contains("ROLE_ADMIN")) {
//        	System.out.print("hiii");
            response.sendRedirect(isMobile ? "api/admin/" : "/admin/");
        } else if (roles.contains("ROLE_SERVICEPROVIDER")) {
        	 System.out.print("hello world");
            response.sendRedirect(isMobile ? "api/ServiceProvider/" : "/ServiceProvider/");
        } else {
        	response.sendRedirect(isMobile ? "api/" : "/");
           
        }
    }
}
//
//package com.ecom.config;
//
//import java.io.IOException;
//import java.util.Collection;
//import java.util.Set;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.AuthorityUtils;
//import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
//import org.springframework.stereotype.Service;
//
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//
//import com.ecom.model.UserDtls;
//import com.ecom.repository.UserRepository;
//
//@Service
//public class AuthSucessHandlerImpl implements AuthenticationSuccessHandler {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Override
//    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
//                                        Authentication authentication) throws IOException, ServletException {
//        String fcmToken = request.getParameter("fcmToken");
//        String username = authentication.getName();
//
//        UserDtls user = userRepository.findByEmail(username);
////        if (user != null) {
////            user.setFcmToken(fcmToken);
////            userRepository.save(user);
////        }
//
//        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
//        Set<String> roles = AuthorityUtils.authorityListToSet(authorities);
//
//        if (roles.contains("ROLE_ADMIN")) {
//            response.sendRedirect("/admin/");
//        } else if (roles.contains("ROLE_SERVICEPROVIDER")) {
//        	if (user != null) {
//                user.setFcmToken(fcmToken);
//                userRepository.save(user);
//            }
//            response.sendRedirect("/ServiceProvider/");
//        } else {
//        	if (user != null) {
//                user.setFcmToken(fcmToken);
//                userRepository.save(user);
//            }
//            response.sendRedirect("/");
//        }
//    }
//}