package com.security.spring_security.service;

import com.security.spring_security.entity.User;
import com.security.spring_security.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager; // now authenticate with password also, along with username

    @Autowired
    private JwtService jwtService;

    public User register(User user){
        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword())); //encode the password before saving
        return repository.save(user);
    }

    public ResponseEntity<?> verify(User user){
       Authentication authentication =  authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getUserName(),user.getPassword()));
//        Optional<User> getUser = repository.findByUserName(user.getUserName());
        if (!authentication.isAuthenticated()){
            return new ResponseEntity<>("User not found", HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(jwtService.generateToken(user), HttpStatus.CREATED);
    }
}
