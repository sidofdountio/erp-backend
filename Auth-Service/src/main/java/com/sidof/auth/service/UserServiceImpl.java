package com.sidof.auth.service;

import com.sidof.auth.Exception.ApiException;
import com.sidof.auth.model.User;
import com.sidof.auth.model.UserLoginDevice;
import com.sidof.auth.repo.UserLoginDeviceRepository;
import com.sidof.auth.repo.UserRepository;
import com.sidof.auth.request.RegistrationRequest;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * <blockquote><pre>
 * Author   : @Dountio
 * LinkedIn : @SidofDountio
 * GitHub   : @SidofDountio
 * Version  : V1.0
 * Email    : sidofdountio406@gmail.com
 * Since    : 12/7/25
 * </blockquote></pre>
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserLoginDeviceRepository deviceRepository;

    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User register(RegistrationRequest request) {

        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalStateException("Email already exists");
        }

        var role = roleService.getRoleByName("USER");

        User user = new User();
        user.setUserUuid(UUID.randomUUID().toString());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setRole(role);
        user.setEnable(true);

        log.info("Saving new user {}",user.getEmail());
        return userRepository.save(user);
    }


    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + email));
    }

    @Override
    public void resetLoginAttempts(String email) {
        User user = getUserByEmail(email);
        user.setFailedLoginAttempts(0);
        userRepository.save(user);
    }



    @Override
    public void updateLoginAttempts(String email) {
        User user = getUserByEmail(email);
        user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
        userRepository.save(user);
    }

    @Override
    public void setLastLogin(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

    }

    @Override
    public void addLoginDevice(Long userId, String deviceName, String client, String ipAddress) {
        User user = userRepository.findById(userId).orElseThrow();

        UserLoginDevice device = new UserLoginDevice();
        device.setUser(user);
        device.setDeviceName(deviceName);
        device.setClient(client);
        device.setIpAddress(ipAddress);
        device.setLoginAt(LocalDateTime.now());

        deviceRepository.save(device);
    }

    @Override
    public boolean verifyQrCode(String userUuiId, String code) {
        return false;
    }

    @Override
    public boolean isMfaEnabled(Long userId) {
        return userRepository.findById(userId)
                .map(User::isMfa)
                .orElse(false);
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }
}
