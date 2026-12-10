package com.telekom.user_service.service;

import com.telekom.user_service.dto.RegisterUserRequest;
import com.telekom.user_service.dto.UpdateUserRequest;
import com.telekom.user_service.dto.UserResponse;
import com.telekom.user_service.entity.Role;
import com.telekom.user_service.entity.User;
import com.telekom.user_service.exception.DuplicateEmailException;
import com.telekom.user_service.exception.UserNotFoundException;
import com.telekom.user_service.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse registerUser(RegisterUserRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException("Email already registered");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));

        user.setRole(Role.USER);

        return toResponse(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse getUserById(Long id) {
        User user = getUserEntity(id);
        return toResponse(user);
    }

    public UserResponse updateUser(Long id, UpdateUserRequest request) {

        User user = getUserEntity(id);

        boolean emailUsedByAnotherUser =
                userRepository.findByEmail(request.email())
                        .filter(existing -> !existing.getId().equals(id))
                        .isPresent();

        if (emailUsedByAnotherUser) {
            throw new DuplicateEmailException("Email already registered");
        }

        user.setName(request.name());
        user.setEmail(request.email());

        return toResponse(userRepository.save(user));
    }

    public void deleteUser(Long id) {
        User user = getUserEntity(id);
        userRepository.delete(user);
    }

    private User getUserEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found: " + id));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
