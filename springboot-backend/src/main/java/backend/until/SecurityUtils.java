package backend.until;

import backend.entity.User;
import backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    @Autowired
    private UserRepository userRepository;

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    public void verifyUserAccess(Long targetUserId) {
        if (targetUserId == null) {
            throw new AccessDeniedException("Thiếu thông tin người dùng");
        }
        if (isAdmin()) {
            return;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Vui lòng đăng nhập");
        }
        User currentUser = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Tài khoản không hợp lệ"));
        if (!currentUser.getId().equals(targetUserId)) {
            throw new AccessDeniedException("Bạn không có quyền truy cập dữ liệu của người dùng khác");
        }
    }
}
