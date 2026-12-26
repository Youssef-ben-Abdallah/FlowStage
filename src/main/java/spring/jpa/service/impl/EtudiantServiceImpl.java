package spring.jpa.service.impl;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.jpa.exception.BusinessException;
import spring.jpa.exception.ResourceNotFoundException;
import spring.jpa.model.Etudiant;
import spring.jpa.model.User;
import spring.jpa.repository.EtudiantRepository;
import spring.jpa.service.EtudiantService;
import spring.jpa.service.UserService;

@Service
@Transactional
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final UserService userService;

    public EtudiantServiceImpl(EtudiantRepository etudiantRepository, UserService userService) {
        this.etudiantRepository = etudiantRepository;
        this.userService = userService;
    }

    @Override
    public Etudiant creer(Etudiant etudiant) {
        if (etudiantRepository.existsByMatricule(etudiant.getMatricule())) {
            throw new BusinessException("Un étudiant avec le matricule '" + etudiant.getMatricule() + "' existe déjà.");
        }
        if (etudiantRepository.existsByEmail(etudiant.getEmail())) {
            throw new BusinessException("Un utilisateur avec l'email '" + etudiant.getEmail() + "' existe déjà.");
        }
        return etudiantRepository.save(etudiant);
    }

    @Override
    public Etudiant creerAvecCompte(Etudiant etudiant, String username, String rawPassword) {
        User user = userService.creerUtilisateur(username, rawPassword, "ETUDIANT");
        etudiant.setUser(user);
        return creer(etudiant);
    }

    @Override
    public Etudiant modifier(Long id, Etudiant details) {
        Etudiant existant = trouverParId(id);
        if (!existant.getMatricule().equals(details.getMatricule())
                && etudiantRepository.existsByMatricule(details.getMatricule())) {
            throw new BusinessException("Un étudiant avec le matricule '" + details.getMatricule() + "' existe déjà.");
        }
        if (!existant.getEmail().equalsIgnoreCase(details.getEmail())
                && etudiantRepository.existsByEmail(details.getEmail())) {
            throw new BusinessException("L'email '" + details.getEmail() + "' est déjà utilisé.");
        }
        existant.setNom(details.getNom());
        existant.setPrenom(details.getPrenom());
        existant.setEmail(details.getEmail());
        existant.setTelephone(details.getTelephone());
        existant.setMatricule(details.getMatricule());
        existant.setFiliere(details.getFiliere());
        existant.setNiveau(details.getNiveau());
        return etudiantRepository.save(existant);
    }

    @Override
    public void supprimer(Long id) {
        Etudiant existant = trouverParId(id);
        if (existant.getUser() != null) existant.getUser().setActived(false);
        etudiantRepository.delete(existant);
    }

    @Override
    @Transactional(readOnly = true)
    public Etudiant trouverParId(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable avec l'id : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Etudiant trouverParUsername(String username) {
        return etudiantRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun étudiant associé au compte : " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> listerTous() {
        return etudiantRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Etudiant> rechercher(String motCle, Pageable pageable) {
        String mc = motCle == null ? "" : motCle.trim();
        return mc.isEmpty()
                ? etudiantRepository.findAll(pageable)
                : etudiantRepository.rechercher(mc, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Etudiant> listerParEnseignant(Long enseignantId) {
        return etudiantRepository.findEtudiantsByEnseignantId(enseignantId);
    }
}
