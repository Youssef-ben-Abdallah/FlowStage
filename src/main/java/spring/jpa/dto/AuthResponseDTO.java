package spring.jpa.dto;

import java.util.List;

public class AuthResponseDTO {

    private String token;
    private String type = "Bearer";
    private long expiresInMs;
    private UserInfoDTO user;

    public AuthResponseDTO() {
    }

    public AuthResponseDTO(String token, long expiresInMs, UserInfoDTO user) {
        this.token = token;
        this.expiresInMs = expiresInMs;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getExpiresInMs() {
        return expiresInMs;
    }

    public void setExpiresInMs(long expiresInMs) {
        this.expiresInMs = expiresInMs;
    }

    public UserInfoDTO getUser() {
        return user;
    }

    public void setUser(UserInfoDTO user) {
        this.user = user;
    }

    public static class UserInfoDTO {
        private String username;
        private List<String> roles;
        private Long personneId;
        private String nom;
        private String prenom;
        private String email;

        public UserInfoDTO() {
        }

        public UserInfoDTO(String username, List<String> roles, Long personneId, String nom, String prenom, String email) {
            this.username = username;
            this.roles = roles;
            this.personneId = personneId;
            this.nom = nom;
            this.prenom = prenom;
            this.email = email;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public List<String> getRoles() {
            return roles;
        }

        public void setRoles(List<String> roles) {
            this.roles = roles;
        }

        public Long getPersonneId() {
            return personneId;
        }

        public void setPersonneId(Long personneId) {
            this.personneId = personneId;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getPrenom() {
            return prenom;
        }

        public void setPrenom(String prenom) {
            this.prenom = prenom;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }
}
