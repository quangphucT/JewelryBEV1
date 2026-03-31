package com.jewelry.jewelry_management_system.model.Email;

import com.jewelry.jewelry_management_system.entity.for_authentication.User;
import lombok.Data;



@Data
public class EmailForgotPasswordDetails {
    private User receiver;      // hoặc String email nếu bạn không muốn dùng object
    private String subject;
    private String body;
}
