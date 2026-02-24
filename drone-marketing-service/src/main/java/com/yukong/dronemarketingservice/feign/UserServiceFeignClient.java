package com.yukong.dronemarketingservice.feign;

import com.yukong.dronecommon.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "drone-user-service")
public interface UserServiceFeignClient {
    
    @GetMapping("/users/profile/{userId}")
    UserDTO getUserById(@PathVariable("userId") Long userId);
}