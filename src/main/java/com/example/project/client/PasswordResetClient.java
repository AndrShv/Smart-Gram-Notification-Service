package com.example.project.client;


import com.example.project.configs.FeignClientInterceptor;
import com.example.project.dto.ForgotPasswordDTO;
import com.example.project.dto.ResetPasswordDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "auth-password-reset",
        url = "${AUTH_SERVICE_URL}",
        configuration = FeignClientInterceptor.class
)
public interface PasswordResetClient {

    @PostMapping("/api/password/reset/request")
    void requestReset(@RequestBody ForgotPasswordDTO dto);

    @PostMapping("/api/password/reset/confirm")
    void confirmReset(@RequestBody ResetPasswordDTO dto);
}

