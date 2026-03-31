package com.jewelry.jewelry_management_system.api.Authentication;
import com.jewelry.jewelry_management_system.model.Authentication.*;
import com.jewelry.jewelry_management_system.service.Authentication.AuthenticationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/auth/")

public class AuthenticationAPI {
    @Autowired
    AuthenticationService authenticationService;

    @PostMapping("sign-up")
    public ResponseEntity<?> signUp(@Valid @RequestBody SignUpRequest signUpRequest){
             authenticationService.signUp(signUpRequest);
             Map<String, Object> response = new LinkedHashMap<>();
             response.put("message","Sign Up Successful");
             return ResponseEntity.ok(response);
    }

    @PostMapping("sign-in")
    public ResponseEntity<?> signIn(@Valid @RequestBody SignInRequest signInRequest, HttpServletResponse httpResponse){
        SignInResponseWithRefreshToken signInResponse = authenticationService.signIn(signInRequest);
        ResponseCookie refreshCookie = ResponseCookie
                .from("refreshToken", signInResponse.getRefreshToken())
                .httpOnly(true)
//                .secure(true) // production only
                .secure(false)
                .path("/")
                .maxAge(60 * 60)
//                .sameSite("Strict")
                .sameSite("Lax")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        ResponseCookie accessCookie = ResponseCookie
                .from("accessToken", signInResponse.getAccessToken())
                .httpOnly(true)
//                .secure(true) // production only
                .secure(false)
                .path("/")
                .maxAge(15 * 60)
//                .sameSite("Strict")
                .sameSite("Lax")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message","Sign In Successful");
        response.put("data", signInResponse.getSignInResponse());
        return ResponseEntity.ok(response);
    }
    @PostMapping("forgot-password")
    public ResponseEntity forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest){
          authenticationService.forgotPassword(forgotPasswordRequest);
          Map<String, Object> response = new LinkedHashMap<>();
          response.put("message","Forgot Password Successful");
          return ResponseEntity.ok(response);
    }
    @PostMapping("reset-password")
    public ResponseEntity resetPassword(@Valid @RequestBody ResetPasswordRequest resetPasswordRequest){

        authenticationService.resetPassword(resetPasswordRequest);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message","Reset Password Successful");
        return ResponseEntity.ok(response);
    }
    @PostMapping("verify-otp")
    public ResponseEntity verifyOtp(@Valid @RequestBody VerifyOtpRequest verifyOtpRequest){
       authenticationService.verifyOtp(verifyOtpRequest);
       Map<String, Object> response = new LinkedHashMap<>();
       response.put("message","Verify OTP Successful");
       return ResponseEntity.ok(response);
    }
    @PostMapping("resend-otp")
    public ResponseEntity resendOtp(@Valid @RequestBody ResendOtpRequest resendOtpRequest){
        authenticationService.resendOtp(resendOtpRequest);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message","Resend OTP Successful");
        return ResponseEntity.ok(response);
    }
    @PostMapping("refresh-token")
    public ResponseEntity refreshToken(@CookieValue("refreshToken") String refreshToken,  HttpServletResponse httpResponse) {
        Map<String, Object> response =  authenticationService.refreshToken(refreshToken);
        String newAccessToken = (String) response.get("accessToken");
        ResponseCookie accessCookie = ResponseCookie
                .from("accessToken", newAccessToken)
                .httpOnly(true)
                .secure(false) // true khi production
                .path("/")
                .maxAge(5 * 60) // 15 phút
                .sameSite("Lax")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());

        return ResponseEntity.ok().body(Map.of("message", "Token refreshed"));
    }
    @PostMapping("social")
    public ResponseEntity loginSocial(@RequestBody LoginSocialRequest request,  HttpServletResponse httpResponse) {
        Map<String, Object> response = authenticationService.loginSocial(request.getIdToken());
        ResponseCookie refreshCookie = ResponseCookie
                .from("refreshToken", (String) response.get("refreshToken"))
                .httpOnly(true)
//                .secure(true) // production only
                .secure(false)
                .path("/")
                .maxAge(5*60)
//                .sameSite("Strict")
                .sameSite("Lax")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        ResponseCookie accessCookie = ResponseCookie
                .from("accessToken", (String) response.get("accessToken"))
                .httpOnly(true)
//                .secure(true) // production only
                .secure(false)
                .path("/")
                .maxAge(1 * 60)
//                .sameSite("Strict")
                .sameSite("Lax")
                .build();

        httpResponse.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        Map<String, Object> finalResponse = new LinkedHashMap<>();
        finalResponse.put("message","Login Successful");
        finalResponse.put("email", response.get(("email")));
        finalResponse.put("role", response.get("role"));
        finalResponse.put("customerId", response.get("customerId"));
        return ResponseEntity.ok(finalResponse);
    }
    @PostMapping("check-provider")
    public ResponseEntity<?> checkProvider(@RequestBody CheckingProviderRequest cpRequest) {
        Map<String, Object> response = authenticationService.checkProvider(cpRequest);
        return ResponseEntity.ok(response);

    }

}
