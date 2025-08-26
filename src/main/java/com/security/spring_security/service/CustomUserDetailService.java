package com.security.spring_security.service;

import com.security.spring_security.entity.User;
import com.security.spring_security.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CustomUserDetailService implements UserDetailsService {

    @Autowired
    private UserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> user = repository.findByUserName(username);
        if (user.isEmpty()){
            System.out.println("User not present");
            throw new UsernameNotFoundException("username not found exception");
        }
        return new CustomUserDetail(user.get());
    }
}
