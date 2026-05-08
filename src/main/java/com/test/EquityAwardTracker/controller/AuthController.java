package com.test.EquityAwardTracker.controller;

import com.test.EquityAwardTracker.dto.*;
import com.test.EquityAwardTracker.security.JwtUtil;
import com.test.EquityAwardTracker.service.CustomUserDetailsService;
import com.test.EquityAwardTracker.service.PasswordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/eat")
@CrossOrigin("*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtils;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private PasswordService passwordService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticateUser(@RequestBody LoginRequest user) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getUsername().toUpperCase(),
                            user.getPassword()
                    )
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

            String jwt = jwtUtils.generateToken(userDetails);

            return ResponseEntity.ok(LoginResponse.success(jwt));
        }catch(UsernameNotFoundException e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(LoginResponse.failure(
                            "INVALID_USERNAME",
                            "No user with this username"
                    ));
        }catch(BadCredentialsException e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(LoginResponse.failure(
                            "INVALID_CREDENTIALS",
                            "Invalid username or password"
                    ));
        }catch (DisabledException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(LoginResponse.failure(
                            "USER_INACTIVE",
                            "Your account is inactive. Please contact administrator."
                    ));
        }
    }

    @PostMapping("/forgotPassword")
    public ResponseEntity<ApiResponse> forgetPassword(@RequestBody ForgetPasswordRequest forgetPasswordRequest){
        try{
            passwordService.resetPassword(forgetPasswordRequest);
            return ResponseEntity.ok(ApiResponse.success("Password reset successfully"));
        } catch (Exception e) {
            return  ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }
}
