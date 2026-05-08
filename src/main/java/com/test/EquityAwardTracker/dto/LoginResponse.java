package com.test.EquityAwardTracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {

    private boolean success;
    private String token;
    private String errorCode;
    private String message;


    public static LoginResponse success(String token) {
        LoginResponse r = new LoginResponse();
        r.success = true;
        r.token = token;
        r.message = "Login Success";
        return r;
    }


    public static LoginResponse failure(String code, String message) {
        LoginResponse r = new LoginResponse();
        r.success = false;
        r.errorCode = code;
        r.message = message;
        return r;
    }

}