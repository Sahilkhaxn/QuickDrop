package com.QuickDrop.QuickDrop.Controller;

import com.QuickDrop.QuickDrop.Dtos.*;
import com.QuickDrop.QuickDrop.Entity.DeliveryPartner;
import com.QuickDrop.QuickDrop.Entity.User;
import com.QuickDrop.QuickDrop.Entity.UserRole;
import com.QuickDrop.QuickDrop.GlobalException.QuickDropException;
// Correct import
import com.QuickDrop.QuickDrop.JWT_COMPONENTS.JwtTokenProvider;
import com.QuickDrop.QuickDrop.Repository.DeliveryPartnerRepository;
import com.QuickDrop.QuickDrop.Repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserRepository userRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register/user")
    public ResponseEntity<ApiResponse<String>> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        try {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new QuickDropException("Email already registered");
            }
            if (userRepository.existsByPhone(request.getPhone())) {
                throw new QuickDropException("Phone number already registered");
            }

            User user = new User();
            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setRole(UserRole.USER);
            user.setAddress(request.getAddress()); // Fixed method name

            userRepository.save(user);
            log.info("User registered successfully: {}", request.getEmail());

            return ResponseEntity.ok(ApiResponse.success("User registered successfully"));

        } catch (QuickDropException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error registering user: ", e);
            throw new QuickDropException("Failed to register user: " + e.getMessage());
        }
    }

    @PostMapping("/register/delivery-partner")
    public ResponseEntity<ApiResponse<String>> registerDeliveryPartner(
            @Valid @RequestBody DeliveryPartnerRegistrationRequest request) {
        try {
            if (deliveryPartnerRepository.existsByEmail(request.getEmail())) {
                throw new QuickDropException("Email already registered");
            }
            if (deliveryPartnerRepository.existsByPhone(request.getPhone())) {
                throw new QuickDropException("Phone number already registered");
            }

            DeliveryPartner partner = new DeliveryPartner();
            partner.setName(request.getName());
            partner.setEmail(request.getEmail());
            partner.setPhone(request.getPhone());
            partner.setPassword(passwordEncoder.encode(request.getPassword()));
            partner.setVehicleType(request.getVehicleType());
            partner.setVehicleNumber(request.getVehicleNumber());
            partner.setAddress(request.getAddress()); // Fixed method name
            partner.setVerified(false);
            partner.setAvailable(false);

            deliveryPartnerRepository.save(partner);
            log.info("Delivery partner registered successfully: {}", request.getEmail());

            return ResponseEntity.ok(ApiResponse.success("Delivery partner registered successfully"));

        } catch (QuickDropException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error registering delivery partner: ", e);
            throw new QuickDropException("Failed to register delivery partner: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            String email = request.getEmail();
            UserRole role;
            Long userId;
            String name;

            Optional<User> user = userRepository.findByEmail(email);
            if (user.isPresent()) {
                role = user.get().getRole();
                userId = user.get().getId();
                name = user.get().getName();
            } else {
                Optional<DeliveryPartner> partner = deliveryPartnerRepository.findByEmail(email);
                if (partner.isPresent()) {
                    role = UserRole.DELIVERY_PARTNER;
                    userId = partner.get().getId();
                    name = partner.get().getName();
                } else {
                    throw new QuickDropException("Invalid credentials");
                }
            }

            String jwt = tokenProvider.generateToken(email, role, userId);
            LoginResponse loginResponse = new LoginResponse(jwt, role, userId, name, email);

            log.info("User logged in successfully: {}", email);
            return ResponseEntity.ok(ApiResponse.success(loginResponse, "Login successful"));

        } catch (AuthenticationException ex) {
            log.warn("Login failed for user: {}", request.getEmail());
            throw new QuickDropException("Invalid email or password");
        }
    }
}
