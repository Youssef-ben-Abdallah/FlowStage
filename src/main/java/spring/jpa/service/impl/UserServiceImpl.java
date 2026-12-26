package spring.jpa.service.impl;

import java.util.Collections;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.jpa.exception.BusinessException;
import spring.jpa.exception.ResourceNotFoundException;
import spring.jpa.model.Role;
import spring.jpa.model.User;
import spring.jpa.repository.RoleRepository;
import spring.jpa.repository.UserRepository;
import spring.jpa.service.UserService;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User creerUtilisateur(String username, String rawPassword, String roleName) {
        if (rawPassword == null || rawPassword.isBlank() || rawPassword.length() < 12
                || rawPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("Mot de passe requis : 12 caractères minimum, 72 octets maximum.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("Le nom d'utilisateur '" + username + "' existe déjà.");
        }
        Role role = roleRepository.findById(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle introuvable : " + roleName));
        User user = new User(username, passwordEncoder.encode(rawPassword), true, Collections.singleton(role));
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User trouverParUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
}
