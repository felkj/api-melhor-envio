package com.api_frete.gft.domain.services;

import com.api_frete.gft.domain.dto.model.RegisterDTO;
import com.api_frete.gft.domain.dto.model.UserDTO;
import com.api_frete.gft.domain.model.User;
import com.api_frete.gft.domain.repository.UserRepository;
import com.api_frete.gft.exceptions.ResourceAlreadyExistHandle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;



    public User register(RegisterDTO registerDTO){
        if(registerDTO == null){
            throw new NullPointerException("Login não pode ser nulo.");
        }
        User example = (User) userRepository.findByLogin(registerDTO.login());
        if(example != null){
            throw new ResourceAlreadyExistHandle("Usuário já existe tente outro login unico ou email.");
        }
        String passwordHash = passwordEncoder.encode(registerDTO.password());
        User user = new User();
        user.setLogin(registerDTO.login());
        user.setPassword(passwordHash);
        user.setRole(registerDTO.role());

        return userRepository.save(user);

    }
}
