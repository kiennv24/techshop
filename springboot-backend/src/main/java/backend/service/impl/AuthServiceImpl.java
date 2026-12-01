package backend.service.impl;

import backend.dto.request.LoginRequest;
import backend.dto.request.RegisterRequest;
import backend.dto.response.AuthResponse;
import backend.entity.User;
import backend.exception.InvalidCredentialsException;
import backend.repository.UserRepository;
import backend.services.AuthService;
import backend.until.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Override
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail() != null ? request.getEmail().trim() : "";
        String phone = request.getPhone() != null ? request.getPhone().trim() : null;

        if (email.isEmpty()) {
            throw new RuntimeException("Vui lòng nhập địa chỉ email");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email này đã được đăng ký");
        }
        if (phone != null && !phone.isEmpty() && userRepository.existsByPhone(phone)) {
            throw new RuntimeException("Số điện thoại này đã được đăng ký");
        }
        
        User user = new User();
        user.setEmail(email);
        user.setName(request.getName() != null ? request.getName().trim() : "");
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(phone != null && !phone.isEmpty() ? phone : null);
        user.setAddress(request.getAddress() != null ? request.getAddress().trim() : null);
        user.setRole("user");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        user = userRepository.save(user);
        
        // CẬP NHẬT: Sinh JWT Token thật chứa cả Email và ID kiểu Long
        String token = tokenProvider.generateToken(user.getEmail(), user.getId());
        
        AuthResponse response = new AuthResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAddress(user.getAddress());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setToken(token);
        
        return response;
    }
    
    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        if (user.isAccountLocked()) {
            throw new InvalidCredentialsException("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên!");
        }
        
        // CẬP NHẬT: Sinh JWT Token thật chứa cả Email và ID kiểu Long khi đăng nhập
        String token = tokenProvider.generateToken(user.getEmail(), user.getId());
        
        AuthResponse response = new AuthResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAddress(user.getAddress());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setToken(token);
        
        return response;
    }
}