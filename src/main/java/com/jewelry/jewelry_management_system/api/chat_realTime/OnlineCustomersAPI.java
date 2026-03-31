package com.jewelry.jewelry_management_system.api.chat_realTime;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin("*")
@SecurityRequirement(name = "api")
public class OnlineCustomersAPI {
    @Autowired
    StringRedisTemplate stringRedisTemplate;
    @GetMapping("/api/admin/online-customers")
    public List<String> getOnlineCustomers() {
        Map<Object, Object> onlineCustomers = stringRedisTemplate.opsForHash().entries("onlineCustomers");
        List<String> result = new ArrayList<>();
        for (Object key : onlineCustomers.keySet()) {
            result.add((String) key);
        }
        return result;
    }
}
