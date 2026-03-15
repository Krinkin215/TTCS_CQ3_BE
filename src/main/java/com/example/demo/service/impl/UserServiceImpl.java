package com.example.demo.service.impl;

import com.example.demo.dto.request.*;
import com.example.demo.dto.response.UserResponseDTO;
import com.example.demo.entity.UserEntity;
<<<<<<< HEAD
import com.example.demo.enums.Role;
import com.example.demo.respository.UserRepository;
=======
import com.example.demo.entity.UserStreakEntity;
import com.example.demo.enums.Role;
import com.example.demo.respository.UserRepository;
import com.example.demo.respository.UserStreakRepository;
>>>>>>> 6c02d6b2eccc1a11e941f54bc99c8e2c2ba4e30e
import com.example.demo.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
<<<<<<< HEAD
=======
    private final UserStreakRepository userStreakRepository;
>>>>>>> 6c02d6b2eccc1a11e941f54bc99c8e2c2ba4e30e
    private final PasswordEncoder passwordEncoder;

    //PasswordEncoder la bean khai bao trong SecurityConfig
    //Dung BCrypt de hash password, khong luu mat khau that vao DB

    //Method này chuyển Entity sang DTO, dùng chung cho register và login (toResponseDTO)
    private UserResponseDTO toResponseDTO(UserEntity user) {
        return UserResponseDTO.builder()
                .fullName(user.getFullName())
                .email(user.getEmail())
                .dateOfBirth(user.getDateOfBirth())
<<<<<<< HEAD
                // .totalScore(user.getTotalScore())
                // .rank(user.getRank())
=======
>>>>>>> 6c02d6b2eccc1a11e941f54bc99c8e2c2ba4e30e
                .role(user.getRole().name()) //.name() chuyen enum -> String: "USER" or "ADMIN"
                .createdAt(user.getCreatedAt())
                .build();
    }

//    private final JwtService jwtService;
//    private final AuthenticationManager authenticationManager;
    @Transactional  //dam bao toan ven du lieu khi xay ra cac theo tac lam thay doi DB
    @Override
    public UserResponseDTO register(UserRegisterDTO request) {
    //Ly do tra ve UserResponseDTO la de frontend co the dung duoc du lieu nay ngay khi user dang ki xong
    //Ngoai ra, no ho tro dang nhap ngay; hoac tao mot cao popup chao mung nguoi moi dang ky tai khoan
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã được sử dung trước đây");
        }

        if(!request.getPassword().equals(request.getRetypePassword())) {
            throw new RuntimeException("Mật khẩu nhập lại không khớp");
        }

        //Tạo entity từ DTO để lưu vào DB
        UserEntity user = UserEntity.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .dateOfBirth(request.getDateOfBirth())
                .role(Role.USER)  //mặc định là user
<<<<<<< HEAD
                // .totalScore(0)
=======
>>>>>>> 6c02d6b2eccc1a11e941f54bc99c8e2c2ba4e30e
                .build();

        UserEntity savedUser = userRepository.save(user);
        // save() tra ve entity da luu, co du thong tin bao gom user_id, created_at

<<<<<<< HEAD
=======
        // Tạo UserStreak mặc định khi đăng ký
        // currentStreak, longestStreak mặc định = 0 nhờ @PrePersist
        UserStreakEntity streak = new UserStreakEntity();
        streak.setUser(savedUser);
        userStreakRepository.save(streak);

>>>>>>> 6c02d6b2eccc1a11e941f54bc99c8e2c2ba4e30e
        //Dung dto de tra ve, khong tra thang entity, vi chua thong tin nhay cam (password)
        return toResponseDTO(savedUser);

        //Hoac gop 2 dong cuoi
        //return toResponseDTO(userRepository.save(user));

    }

    @Override
    public UserResponseDTO login(UserLoginDTO request) {

        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email sai hoặc mật khẩu không chính xác"));

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())) { //Cai nay khong dung equals() duoc vi password da duoc ma hoa
            throw new RuntimeException("Email hoặc mật khẩu không chính xác");
        }

        return toResponseDTO(user);
    }

    @Transactional
    @Override
    public void changePassword(String email, ChangePasswordDTO request) {

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Người dùng chưa đăng kí tài khoản"));

        if(!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Mật khẩu hiện tại chưa chính xác");
        }

        if(!request.getNewPassword().equals(request.getRetypePassword())) {
            throw new RuntimeException("Mật khẩu nhập lại không khớp");
        }

        //Lưu ý: Chỗ này phải viết theo quy định: plaintext(mk nhập vào) trước, rồi mới đến mk lấy từ DB
        if(passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new RuntimeException("Mật khẩu mới không được trùng với mật khẩu cũ");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    @Override
    public UserResponseDTO update(String email, UserUpdateDTO request) {

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Người dùng chưa đăng ký tài khoản"));
        user.setFullName(request.getFullName());
        user.setDateOfBirth(request.getDateOfBirth());

        return toResponseDTO(userRepository.save(user));
    }

    //Phần dưới này là thao tác Admin - User
    @Override
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll() //lấy tất cả UserEntity từ DB, trả về List<UserEntity>
                .stream() //chuyển List thành Stream để xử lý từng phần tử
                .map(this::toResponseDTO) //goi hàm toResponseDTO để chuyển thành UserResponseDTO (bảo mật)
                .collect(Collectors.toList()); //gom kết quả lại rồi trả về
    }

    @Override
    public UserResponseDTO getUserByEmail(String email) {

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Người dùng chưa đăng ký tài khoản"));
        return toResponseDTO(user);

    }

    @Transactional
    @Override
    public void deleteUser(String email) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Người dùng chưa đăng ký tài khoản"));
        userRepository.delete(user);
    }
}
