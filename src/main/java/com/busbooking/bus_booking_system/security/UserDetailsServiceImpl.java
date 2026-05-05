package com.busbooking.bus_booking_system.security;

import com.busbooking.bus_booking_system.entity.User;
import com.busbooking.bus_booking_system.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 尝试按手机号或uid加载用户
        return userRepository.findByMobile(username)
                .orElseGet(() -> userRepository.findByUid(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with mobile or uid: " + username)));
    }
}


