package com.jewelry.jewelry_management_system.model.Email;

import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import lombok.Data;

import java.util.Date;

@Data
public class EmailDetails {
    private User receiver;      // hoặc String email nếu bạn không muốn dùng object
    private String subject;
    private String otpCode;
    private Date expiryTime;
}
