package com.jewelry.jewelry_management_system.service.Authentication;

import com.jewelry.jewelry_management_system.entity.for_authentication.OtpVerification;
import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import com.jewelry.jewelry_management_system.model.Email.EmailDetails;
import com.jewelry.jewelry_management_system.repository.Authentication.AuthenticationRepository;
import com.jewelry.jewelry_management_system.repository.Authentication.OtpVerificationRepository;
import com.jewelry.jewelry_management_system.service.Email.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Random;

@Service
public class OtpService {
    @Autowired
    OtpVerificationRepository otpVerificationRepository;
    @Autowired
    AuthenticationRepository authenticationRepository;
    @Autowired
    EmailService emailService;
    private final Random random = new Random();
    // Hàm tạo OTP
    public String generateOtp() {
        int otp = 100000 + random.nextInt(900000); // 6 chữ số
        return String.valueOf(otp);
    }

    // Lưu OTP vào DB
    public void saveOtp(User user, String otp) {
        OtpVerification entity = new OtpVerification();
        entity.setOtpCode(otp);
        entity.setExpiryTime(new Date(System.currentTimeMillis() + 1 * 60 * 1000));
        entity.setEmail(user.getEmail());
        entity.setUser(user);
        entity.setUsed(false);
        otpVerificationRepository.save(entity);
    }
    // Hàm xác thực OTP
    public boolean validateOtp(User user, String otpInput) {

        // Lấy OTP mới nhất của user
        OtpVerification otp = otpVerificationRepository.findTopByUserOrderByCreatedAtDesc(user);

//        if (otp == null) {
//            throw new RuntimeException("Không tìm thấy OTP nào, vui lòng thử lại");
//        }
        // Kiểm tra đúng mã
        if (!otp.getOtpCode().equals(otpInput)) {
            throw new RuntimeException("OTP không chính xác");
        }
        // Kiểm tra đã dùng chưa
        if (otp.getUsed()) {
            throw new RuntimeException("OTP này đã được sử dụng");
        }

        // Kiểm tra thời hạn
        if (otp.getExpiryTime().before(new Date())) {
            throw new RuntimeException("OTP đã hết hạn");
        }



        // Nếu hợp lệ → đánh dấu đã dùng
        otp.setUsed(true);
        otpVerificationRepository.save(otp);
        user.setIsVerified(true);
        user.setIsActive(true);
        authenticationRepository.save(user);
        return true;
    }
    // resend
    public void resendOtp(User user) {
        // Sinh OTP mới
        String otpCode = generateOtp();
        Date expiryTime = new Date(System.currentTimeMillis() + 1 * 60 * 1000);

        // Lưu OTP mới
        OtpVerification otp = new OtpVerification();
        otp.setEmail(user.getEmail());
        otp.setOtpCode(otpCode);
        otp.setExpiryTime(expiryTime);
        otp.setUsed(false);
        otp.setUser(user);
        otpVerificationRepository.save(otp);

        // Gửi email OTP
        EmailDetails emailDetails = new EmailDetails();
        emailDetails.setReceiver(user);
        emailDetails.setSubject("Your new OTP Code for User Verification");
        emailDetails.setOtpCode(otpCode);
        emailDetails.setExpiryTime(expiryTime);

        emailService.sendOtpMail(emailDetails);
    }
}
