package com.QuickDrop.QuickDrop.JWT_COMPONENTS;

import com.QuickDrop.QuickDrop.Entity.DeliveryPartner;
import com.QuickDrop.QuickDrop.Entity.User;
import com.QuickDrop.QuickDrop.Entity.UserRole;
import com.QuickDrop.QuickDrop.Repository.DeliveryPartnerRepository;
import com.QuickDrop.QuickDrop.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service("jwtUserDetailsService")
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try to find in users table
        Optional<User> user = userRepository.findByEmail(username);
        if (user.isPresent()) {
            return buildUserDetails(user.get().getEmail(), user.get().getPassword(),
                    user.get().getRole(), user.get().getId());
        }

        // Try to find in delivery partners table
        Optional<DeliveryPartner> deliveryPartner = deliveryPartnerRepository.findByEmail(username);
        if (deliveryPartner.isPresent()) {
            return buildUserDetails(deliveryPartner.get().getEmail(),
                    deliveryPartner.get().getPassword(),
                    UserRole.DELIVERY_PARTNER,
                    deliveryPartner.get().getId());
        }

        throw new UsernameNotFoundException("User not found with email: " + username);
    }

    private UserDetails buildUserDetails(String username, String password, UserRole role, Long userId) {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + role.name())
        );

        return new org.springframework.security.core.userdetails.User(
                username, password, authorities);
    }
}