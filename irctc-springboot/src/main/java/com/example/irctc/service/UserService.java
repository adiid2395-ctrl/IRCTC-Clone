package com.example.irctc.service;

import com.example.irctc.dto.LoginRequest;
import com.example.irctc.dto.RegisterRequest;
import com.example.irctc.model.User;
import com.example.irctc.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private Map<String, String> captchaStore = new HashMap<>();

    public User login(LoginRequest request) {
        return userRepository.findByIdAndPassword(request.getUserId(), request.getPassword());
    }

    public void register(RegisterRequest request) {
        if (userRepository.existsById(request.getUserId())) {
            throw new RuntimeException("User ID already exists!");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match!");
        }
        if (request.getPassword().length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters!");
        }
        if (request.getUserId().equals(request.getPassword())) {
            throw new RuntimeException("Password cannot be same as User ID!");
        }

        User user = new User();
        user.setUserId(request.getUserId());
        user.setPassword(request.getPassword());
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        userRepository.save(user);
    }

    public User getUserById(String userId) {
        return userRepository.findById(userId);
    }

    public String generateCaptcha() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < 5; i++) sb.append(chars.charAt(rnd.nextInt(chars.length())));
        String captcha = sb.toString();
        captchaStore.put("current", captcha);
        return captcha;
    }

    public boolean validateCaptcha(String captcha) {
        return captcha != null && captcha.equalsIgnoreCase(captchaStore.get("current"));
    }

    public String generateUserId() {
        return "USER" + (1000 + new Random().nextInt(9000));
    }
}
