package com.project.auth.controller;
import com.project.auth.model.User;
import com.project.auth.respository.UserRepository;
import com.project.auth.security.JwtUtil;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }
	
    @PostMapping("/register")
	public ResponseEntity<String> register(@RequestBody User user){
		
		String hashedPassword = passwordEncoder.encode(user.getPassword());
		user.setPassword(hashedPassword);
		
		userRepository.createUser(user);
		return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
	}
	
    @PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Map<String, String> request){
		String username = request.get("username");
		String rawPassword = request.get("password");
		
		User user = userRepository.getUsername(username).orElse(null);
		
		if(user == null || !passwordEncoder.matches(rawPassword,user.getPassword())) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or Password");
		}
		
		String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
		return ResponseEntity.ok(Map.of("token",token));
	}
}
