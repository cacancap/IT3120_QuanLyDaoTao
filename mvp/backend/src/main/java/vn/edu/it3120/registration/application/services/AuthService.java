package vn.edu.it3120.registration.application.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.edu.it3120.registration.api.dto.AuthResponse;
import vn.edu.it3120.registration.api.dto.UserInfoDTO;
import vn.edu.it3120.registration.domain.entities.AcademicRecord;
import vn.edu.it3120.registration.domain.exception.BusinessRuleException;
import vn.edu.it3120.registration.domain.model.UserAuthRecord;
import vn.edu.it3120.registration.domain.repositories.IStudentRepository;
import vn.edu.it3120.registration.domain.repositories.IUserAuthRepository;
import vn.edu.it3120.registration.infrastructure.security.JwtTokenProvider;

import java.util.List;

@Service
public class AuthService {

    private final IUserAuthRepository userAuthRepository;
    private final IStudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
            IUserAuthRepository userAuthRepository,
            IStudentRepository studentRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider) {
        this.userAuthRepository = userAuthRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse login(String userId, String rawPassword) {
        UserAuthRecord user = userAuthRepository.findByUserId(userId.trim())
                .orElseThrow(() -> new BusinessRuleException("ERR_AUTH", 401, "Sai mã đăng nhập hoặc mật khẩu."));

        if (!passwordEncoder.matches(rawPassword, user.passwordHash())) {
            throw new BusinessRuleException("ERR_AUTH", 401, "Sai mã đăng nhập hoặc mật khẩu.");
        }

        String token = jwtTokenProvider.generateToken(user.userId(), user.role(), user.fullName());
        return new AuthResponse(token, toUserInfo(user));
    }

    public UserInfoDTO getCurrentUser(String userId) {
        UserAuthRecord user = userAuthRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy tài khoản."));
        return toUserInfo(user);
    }

    private UserInfoDTO toUserInfo(UserAuthRecord user) {
        List<String> passedCourses = "STUDENT".equals(user.role())
                ? studentRepository.findAcademicRecords(user.userId()).stream()
                        .filter(AcademicRecord::isPassed)
                        .map(AcademicRecord::getCourseId)
                        .distinct()
                        .toList()
                : List.of();
        return new UserInfoDTO(
                user.userId(),
                user.fullName(),
                user.email(),
                user.role(),
                user.major(),
                user.cohort(),
                user.department(),
                passedCourses
        );
    }
}
