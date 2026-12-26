package spring.jpa.service.impl;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.jpa.exception.BusinessException;
import spring.jpa.exception.ResourceNotFoundException;
import spring.jpa.model.Enseignant;
import spring.jpa.model.User;
import spring.jpa.repository.EnseignantRepository;
import spring.jpa.service.EnseignantService;
import spring.jpa.service.UserService;

@Service
@Transactional
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final UserService userService;

    public EnseignantServiceImpl(EnseignantRepository enseignantRepository, UserService userService) {
        this.enseignantRepository = enseignantRepository;
        this.userService = userService;
    }

    @Override
    public Enseignant creer(Enseignant enseignant) {
        if (enseignantRepository.existsByMatricule(enseignant.getMatricule())) {
            throw new BusinessException("Un enseignant avec le matricule '" + enseignant.getMatricule() + "' existe déjà.");
        }
        if (enseignantRepository.existsByEmail(enseignant.getEmail())) {
            throw new BusinessException("Un utilisateur avec l'email '" + enseignant.getEmail() + "' existe déjà.");
        }
        return enseignantRepository.save(enseignant);
    }

    @Override
    public Enseignant creerAvecCompte(Enseignant enseignant, String username, String rawPassword) {
        User user = userService.creerUtilisateur(username, rawPassword, "ENSEIGNANT");
        enseignant.setUser(user);
        return creer(enseignant);
    }

    @Override
    public Enseignant modifier(Long id, Enseignant details) {
        Enseignant existant = trouverParId(id);
        if (!existant.getMatricule().equals(details.getMatricule())
                && enseignantRepository.existsByMatricule(details.getMatricule())) {
            throw new BusinessException("Un enseignant avec le matricule '" + details.getMatricule() + "' existe déjà.");
        }
        if (!existant.getEmail().equalsIgnoreCase(details.getEmail())
                && enseignantRepository.existsByEmail(details.getEmail())) {
            throw new BusinessException("L'email '" + details.getEmail() + "' est déjà utilisé.");
        }
        existant.setNom(details.getNom());
        existant.setPrenom(details.getPrenom());
        existant.setEmail(details.getEmail());
        existant.setTelephone(details.getTelephone());
        existant.setMatricule(details.getMatricule());
        existant.setGrade(details.getGrade());
        existant.setSpecialite(details.getSpecialite());
        return enseignantRepository.save(existant);
    }

    @Override
    public void supprimer(Long id) {
        Enseignant existant = trouverParId(id);
        if (existant.getUser() != null) existant.getUser().setActived(false);
        enseignantRepository.delete(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public Enseignant trouverParId(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable avec l'id : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Enseignant trouverParUsername(String username) {
        return enseignantRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun enseignant associé au compte : " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Enseignant> listerTous() {
        return enseignantRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Enseignant> rechercher(String motCle, Pageable pageable) {
        String mc = motCle == null ? "" : motCle.trim();
        return mc.isEmpty()
                ? enseignantRepository.findAll(pageable)
                : enseignantRepository.rechercher(mc, pageable);
    }
}
