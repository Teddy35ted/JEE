package com.project.ega_project.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.project.ega_project.entity.Utilisateur;
import com.project.ega_project.repository.UtilisateurRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("CustomUserDetailsService: Chargement de l'utilisateur: " + username);
        Utilisateur u = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));
        System.out.println("CustomUserDetailsService: Utilisateur trouvé - ID: " + u.getId() + ", Client ID: " + (u.getClient() != null ? u.getClient().getId() : "null"));
        
        // Vérifier si le client associé est actif (sauf pour les admins)
        boolean isEnabled = u.isEnabled();
        if (u.getClient() != null && !u.getClient().getActif() && u.getRole() != com.project.ega_project.model.Role.ROLE_ADMIN) {
            isEnabled = false;
            System.out.println("CustomUserDetailsService: Client inactif - accès refusé pour: " + username);
        }
        
        return new User(u.getUsername(), u.getPassword(), isEnabled, true, true, true,
                List.of(new SimpleGrantedAuthority(u.getRole().name())));
    }
}
