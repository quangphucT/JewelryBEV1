package com.jewelry.jewelry_management_system.service.Authentication;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.jewelry.jewelry_management_system.entity.Token.RefreshToken;
import com.jewelry.jewelry_management_system.entity.for_authentication.AuthProvider;
import com.jewelry.jewelry_management_system.entity.for_authentication.CustomerProfile;
import com.jewelry.jewelry_management_system.entity.for_authentication.Role;
import com.jewelry.jewelry_management_system.entity.for_authentication.User;

import com.jewelry.jewelry_management_system.exception.DuplicationException;
import com.jewelry.jewelry_management_system.exception.NotFoundException;
import com.jewelry.jewelry_management_system.exception.TokenExpiredException;
import com.jewelry.jewelry_management_system.exception.TokenRevokedException;
import com.jewelry.jewelry_management_system.model.Authentication.*;
import com.jewelry.jewelry_management_system.model.Email.EmailDetails;
import com.jewelry.jewelry_management_system.model.Email.EmailForgotPasswordDetails;
import com.jewelry.jewelry_management_system.repository.Authentication.AuthenticationRepository;
import com.jewelry.jewelry_management_system.repository.Authentication.CustomerProfileRepository;
import com.jewelry.jewelry_management_system.repository.Token.RefreshTokenRepository;
import com.jewelry.jewelry_management_system.service.Email.EmailService;
import com.jewelry.jewelry_management_system.service.Token.TokenService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthenticationService implements UserDetailsService {
    @Autowired
    AuthenticationRepository authenticationRepository;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    CustomerProfileRepository customerProfileRepository;
    @Autowired
    TokenService tokenService;
    @Autowired
    EmailService emailService;
    @Autowired
    OtpService otpService;
    @Autowired
    RefreshTokenRepository refreshTokenRepository;
    public void signUp(SignUpRequest signUpRequest){
        User user = new User();
          try {
              user.setEmail(signUpRequest.getEmail());
              user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
              user.setPhone(signUpRequest.getPhone());
              user.setCreatedAt(new Date());
              user.setFullName(signUpRequest.getFullName());
              user.setUpdatedAt(new Date());
              user.setProvider(AuthProvider.LOCAL);
              // lấy role
              Role role = Role.valueOf(signUpRequest.getRole().toString().toUpperCase());
              user.setRole(role);
             if (role == Role.ADMIN) {
                  user.setIsVerified(true);
                  user.setIsActive(true);
              }
              if (role == Role.CUSTOMER) {

                  CustomerProfile profile = new CustomerProfile();
                  profile.setCreatedAt(new Date());
                  profile.setUpdatedAt(new Date());
                  profile.setUser(user);

                  user.setCustomerProfile(profile);
              }
              User savedUser = authenticationRepository.save(user);
              if (role == Role.CUSTOMER) {

                  String otpCode = otpService.generateOtp();
                  otpService.saveOtp(savedUser, otpCode);

                  EmailDetails emailDetails = new EmailDetails();
                  emailDetails.setReceiver(savedUser);
                  emailDetails.setSubject("Your OTP Code for User Verification");
                  emailDetails.setOtpCode(otpCode);
                  emailDetails.setExpiryTime(
                          new Date(System.currentTimeMillis() + 60_000)
                  );

                  emailService.sendOtpMail(emailDetails);
              }


          } catch (Exception e) {
             if(e.getMessage().contains(user.getEmail())){
                 throw new DuplicationException("Email already in use!");
             }else{
                 throw new DuplicationException("Phone already in use!");
             }
          }

    }
    public SignInResponseWithRefreshToken signIn(SignInRequest signInRequest){
          try {
              Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(signInRequest.getEmail(), signInRequest.getPassword()));
              User user = (User) authentication.getPrincipal();

              String accessToken = tokenService.generateAccessToken(user);
              String refreshToken = tokenService.generateRefreshToken(user);
              SignInResponse  signInResponse = new SignInResponse();
              signInResponse.setEmail(user.getEmail());
              signInResponse.setUserId(user.getId());
              signInResponse.setPhone(user.getPhone());
              signInResponse.setRole(user.getRole());
              return new SignInResponseWithRefreshToken(signInResponse, refreshToken, accessToken);
          } catch (BadCredentialsException e) {
              throw new EntityNotFoundException("Email or Password is incorrect!");
          } catch (Exception e) {
              throw new EntityNotFoundException("Something went wrong during sign in");
          }
    }
    public void forgotPassword(ForgotPasswordRequest forgotPasswordRequest){
         User user = authenticationRepository.findUserByEmail(forgotPasswordRequest.getEmail());
         try {
             String resetToken = tokenService.generateResetPasswordToken(user);
             EmailForgotPasswordDetails emailForgotPasswordDetails = new EmailForgotPasswordDetails();
             emailForgotPasswordDetails.setReceiver(user);
             emailForgotPasswordDetails.setSubject("Forgot Password");
             emailForgotPasswordDetails.setBody("http://localhost:3000/reset_password?token=" + resetToken);
             emailService.sendLinkResetPasswordPageMail(emailForgotPasswordDetails);
         } catch (Exception e) {
             throw new NotFoundException("User not found with email: " + forgotPasswordRequest.getEmail());
         }
    }
    public void resetPassword(ResetPasswordRequest resetPasswordRequest){
            User user =  tokenService.verifyResetPasswordToken(resetPasswordRequest.getToken());
        try {
            user.setPassword(passwordEncoder.encode(resetPasswordRequest.getPassword()));
            authenticationRepository.save(user);
        } catch (Exception e) {
            throw new NotFoundException("User not found");
        }
    }
    public void verifyOtp(VerifyOtpRequest verifyOtpRequest) {
        User user = authenticationRepository.findUserByEmail(verifyOtpRequest.getEmail());

        if (user == null) {
            throw new NotFoundException("Account not found with email: " + verifyOtpRequest.getEmail());
        }

        // validate OTP - ở đây nếu OTP sai, hết hạn... thì ném exception riêng
        otpService.validateOtp(user, verifyOtpRequest.getOtpInput());
    }
    public void resendOtp(ResendOtpRequest resendOtpRequest) {
        User user  = authenticationRepository.findUserByEmail(resendOtpRequest.getEmail());
        if (user == null) {
            throw new NotFoundException("User not found with email: " + resendOtpRequest.getEmail());
        }
        otpService.resendOtp(user);
    }
    @Transactional
    public Map<String, Object> loginSocial(String idToken) {
        try {
            // 1. Verify Firebase ID Token
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
            System.out.println(decodedToken);
            String email = decodedToken.getEmail();
            String name = decodedToken.getName();
            String uid = decodedToken.getUid();
            Map<String, Object> firebaseClaims = (Map<String, Object>) decodedToken.getClaims().get("firebase");

            String providerRaw = firebaseClaims != null
                    ? (String) firebaseClaims.get("sign_in_provider")
                    : null;
            if (providerRaw == null) {
                throw new RuntimeException("Cannot detect provider");
            }
            AuthProvider provider;

            switch (providerRaw) {
                case "google.com":
                    provider = AuthProvider.GOOGLE;
                    break;
                case "facebook.com":
                    provider = AuthProvider.FACEBOOK;
                    break;
                default:
                    throw new RuntimeException("Unsupported provider: " + providerRaw);
            }

            // 2. Kiểm tra user trong DB
            User user = authenticationRepository.findUserByEmail(email);

            if (user == null) {
                // 3. Nếu chưa có thì tạo mới
                user = new User();
                user.setFirebaseUid(uid);
                user.setEmail(email);
                user.setFullName(name);
                user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                user.setRole(Role.CUSTOMER);
                user.setProvider(provider);
                user.setIsActive(true);
                user.setIsVerified(true);
                user.setCreatedAt(new Date());
                user.setUpdatedAt(new Date());

                authenticationRepository.save(user);

                // 3.1. Tạo customer profile tương ứng
                CustomerProfile profile = new CustomerProfile();
                profile.setUser(user);   // set quan hệ 1-1
                customerProfileRepository.save(profile);

            } else {
                if (user.getProvider() != provider && user.getProvider() != AuthProvider.LOCAL) {
                    throw new RuntimeException("ACCOUNT_PROVIDER_CONFLICT");
                }
              //  Nếu trước đó là LOCAL → upgrade
                if(user.getProvider() == AuthProvider.LOCAL){
                    user.setProvider(provider);
                    user.setFirebaseUid(uid);
                    authenticationRepository.save(user);
                }
                // Nếu cùng provider
                if (user.getProvider() == provider) {
                    // Có UID nhưng khác → bất thường
                if (!user.getFirebaseUid().equals(uid)) {
                        throw new RuntimeException("FIREBASE_UID_MISMATCH");
                    }
                }
            }
            String accessToken = tokenService.generateAccessToken(user);
            String refreshToken = tokenService.generateRefreshToken(user);


            return Map.of(
                    "customerId", user.getId(),
                    "accessToken", accessToken,
                    "refreshToken", refreshToken,
                    "email", user.getEmail(),
                    "role", user.getRole(),
                    "message", "Login successfully"
            );

        } catch (FirebaseAuthException e) {
            throw new RuntimeException("Invalid Firebase ID token", e);
        }
    }
    public Map<String, Object> checkProvider(CheckingProviderRequest checkingProviderRequest) {
            User user = authenticationRepository.findUserByEmail(checkingProviderRequest.getEmail());

        if (user == null) {
            return Map.of(
                    "exists", false
            );
        }
        return Map.of(
                "exists", true,
                "provider", user.getProvider()
        );
    }
    public Map<String, Object> refreshToken(String refreshToken) {
        RefreshToken tokenInDb = tokenService.verifyRefreshToken(refreshToken);

        // 2. lấy user
        User user = tokenInDb.getUser();
        // 3. tạo access token mới
        String newAccessToken = tokenService.generateAccessToken(user);
        // 4. response
        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", newAccessToken);

        return response;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return authenticationRepository.findUserByEmail(email);
    }
    public User getCurrentAccount() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return user;
    }
}
