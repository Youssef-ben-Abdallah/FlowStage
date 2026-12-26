package spring.jpa.controller.mvc;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration MVC pour les vues statiques SSR (meme approche que Atelier 6 WebMVCConfig).
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final spring.jpa.repository.UserRepository users;

    public WebMvcConfig(spring.jpa.repository.UserRepository users) {
        this.users = users;
    }

    @Override
    public void addInterceptors(org.springframework.web.servlet.config.annotation.InterceptorRegistry registry) {
        registry.addInterceptor(new org.springframework.web.servlet.HandlerInterceptor() {
            @Override
            public boolean preHandle(jakarta.servlet.http.HttpServletRequest request,
                                     jakarta.servlet.http.HttpServletResponse response, Object handler)
                                     throws java.io.IOException {
                var principal = request.getUserPrincipal();
                if (principal == null || users.existsByUsernameAndActivedTrue(principal.getName())) return true;
                new org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler()
                        .logout(request, response, org.springframework.security.core.context.SecurityContextHolder
                                .getContext().getAuthentication());
                if (request.getServletPath().startsWith("/espace/")) response.setStatus(401);
                else response.sendRedirect("/login");
                return false;
            }
        }).addPathPatterns("/accueil", "/admin/**", "/enseignant/**", "/etudiant/**", "/espace/**");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/csr/index.html", "/accueil");

    }
}
