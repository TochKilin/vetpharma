package com.vetpharma.demo.Service;

import com.vetpharma.demo.Mapper.UserMapper;
import com.vetpharma.demo.Repository.RoleRepository;
import com.vetpharma.demo.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
}
