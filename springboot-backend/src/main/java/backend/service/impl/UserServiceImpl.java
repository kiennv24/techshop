package backend.service.impl;

import backend.dto.request.UpdateProfileRequest;
import backend.dto.response.UserResponse;
import backend.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import backend.entity.User;
import backend.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với ID: " + id));

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAddress(user.getAddress());
        response.setAvatar(user.getAvatar());

        return response;
    }

    @Override
    @Transactional
    public void updateUserProfile(Long userId, UpdateProfileRequest updateRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng với ID: " + userId));

        if (updateRequest.getName() != null && !updateRequest.getName().trim().isEmpty()) {
            user.setName(updateRequest.getName().trim());
        }
        if (updateRequest.getPhone() != null) {
            String newPhone = updateRequest.getPhone().trim();
            if (!newPhone.isEmpty() && !newPhone.equals(user.getPhone()) && userRepository.existsByPhone(newPhone)) {
                throw new RuntimeException("Số điện thoại này đã được tài khoản khác sử dụng");
            }
            user.setPhone(newPhone.isEmpty() ? null : newPhone);
        }
        if (updateRequest.getAddress() != null) {
            user.setAddress(updateRequest.getAddress().trim());
        }
        if (updateRequest.getAvatar() != null) {
            user.setAvatar(updateRequest.getAvatar().trim());
        }

        if (updateRequest.getNewPassword() != null && !updateRequest.getNewPassword().trim().isEmpty()) {
            if (updateRequest.getCurrentPassword() == null
                    || !passwordEncoder.matches(updateRequest.getCurrentPassword(), user.getPassword())) {
                throw new RuntimeException("Mật khẩu hiện tại không chính xác");
            }
            if (updateRequest.getNewPassword().trim().length() < 6) {
                throw new RuntimeException("Mật khẩu mới phải có ít nhất 6 ký tự");
            }
            user.setPassword(passwordEncoder.encode(updateRequest.getNewPassword().trim()));
        }

        userRepository.save(user);
    }
}