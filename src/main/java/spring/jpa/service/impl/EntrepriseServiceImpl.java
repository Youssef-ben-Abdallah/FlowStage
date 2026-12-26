package spring.jpa.service.impl;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import spring.jpa.exception.BusinessException;
import spring.jpa.exception.ResourceNotFoundException;
import spring.jpa.model.Entreprise;
import spring.jpa.repository.EntrepriseRepository;
import spring.jpa.service.EntrepriseService;

@Service
@Transactional
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;

    public EntrepriseServiceImpl(EntrepriseRepository entrepriseRepository) {
        this.entrepriseRepository = entrepriseRepository;
    }

    @Override
    public Entreprise creer(Entreprise entreprise) {
        if (entrepriseRepository.existsByNomIgnoreCase(entreprise.getNom())) {
            throw new BusinessException("L'entreprise '" + entreprise.getNom() + "' existe déjà.");
        }
        return entrepriseRepository.save(entreprise);
    }

    @Override
    public Entreprise modifier(Long id, Entreprise details) {
        Entreprise existante = trouverParId(id);
        if (!existante.getNom().equalsIgnoreCase(details.getNom())
                && entrepriseRepository.existsByNomIgnoreCase(details.getNom())) {
            throw new BusinessException("L'entreprise '" + details.getNom() + "' existe déjà.");
        }
        existante.setNom(details.getNom());
        existante.setSecteur(details.getSecteur());
        existante.setAdresse(details.getAdresse());
        existante.setVille(details.getVille());
        existante.setEmail(details.getEmail());
        existante.setTelephone(details.getTelephone());
        existante.setTuteurEntreprise(details.getTuteurEntreprise());
        return entrepriseRepository.save(existante);
    }

    @Override
    public void supprimer(Long id) {
        Entreprise existante = trouverParId(id);
        entrepriseRepository.delete(existante);
    }

    @Override
    @Transactional(readOnly = true)
    public Entreprise trouverParId(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise introuvable avec l'id : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entreprise> listerToutes() {
        return entrepriseRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Entreprise> rechercher(String motCle, Pageable pageable) {
        String mc = motCle == null ? "" : motCle.trim();
        return mc.isEmpty()
                ? entrepriseRepository.findAll(pageable)
                : entrepriseRepository.rechercher(mc, pageable);
    }
}
