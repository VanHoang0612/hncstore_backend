package com.hoang.hncstore_backend.iam.seeder;

import com.hoang.hncstore_backend.iam.entity.Role;
import com.hoang.hncstore_backend.iam.entity.User;
import com.hoang.hncstore_backend.iam.entity.UserCredential;
import com.hoang.hncstore_backend.iam.enums.AuthProvider;
import com.hoang.hncstore_backend.iam.enums.RoleEnum;
import com.hoang.hncstore_backend.iam.enums.UserStatus;
import com.hoang.hncstore_backend.iam.repository.RoleRepository;
import com.hoang.hncstore_backend.iam.repository.UserCredentialRepository;
import com.hoang.hncstore_backend.iam.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

@Component
@Order(2)
@RequiredArgsConstructor
public class UserSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final UserCredentialRepository userCredentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void run(String... args) {
        boolean userExists = userRepository.existsByEmail("admin@gmail.com")
                || userCredentialRepository.existsByUsername("admin");

        if (!userExists) {
            Role adminRole = roleRepository.findByName(RoleEnum.ADMIN.name())
                    .orElseThrow(() -> new IllegalStateException("Role ADMIN chưa được khởi tạo!"));

            User user = User.builder()
                    .phoneNumber("0123456789")
                    .email("admin@gmail.com")
                    .status(UserStatus.ACTIVE)
                    .credentials(new HashSet<>())
                    .roles(new HashSet<>())
                    .build();

            user.addRole(adminRole);

            UserCredential userCredential = UserCredential.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin"))
                    .provider(AuthProvider.LOCAL)
                    .user(user)
                    .build();

            user.addCredential(userCredential);

            userRepository.save(user);
        }
    }
}
