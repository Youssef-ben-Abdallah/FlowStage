package spring.jpa.service;

import spring.jpa.model.User;

public interface UserService {

    User creerUtilisateur(String username, String rawPassword, String roleName);

    User trouverParUsername(String username);

    boolean existsByUsername(String username);
}
