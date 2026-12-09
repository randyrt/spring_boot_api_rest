package com.dev.demo.Service.User;

import com.dev.demo.DTO.User.UserProfileQueryDTO;
import com.dev.demo.Repository.User.JdbcUserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Service associé à l'exemple de requête SQL directe. */
@Service
public class JdbcUserServiceImplementation implements JdbcUserService {

    private final JdbcUserRepository jdbcUserRepository;

    public JdbcUserServiceImplementation(JdbcUserRepository jdbcUserRepository) {
        this.jdbcUserRepository = jdbcUserRepository;
    }

    @Override
    public UserProfileQueryDTO findUserWithProfile(String username) {
        return jdbcUserRepository.findUserWithProfile(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }
}
