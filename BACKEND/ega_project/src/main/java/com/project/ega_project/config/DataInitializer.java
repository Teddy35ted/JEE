package com.project.ega_project.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.project.ega_project.entity.Client;
import com.project.ega_project.entity.Utilisateur;
import com.project.ega_project.model.Role;
import com.project.ega_project.model.Sexe;
import com.project.ega_project.repository.ClientRepository;
import com.project.ega_project.repository.UtilisateurRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UtilisateurRepository utilisateurRepository, ClientRepository clientRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Vérifier si l'admin existe déjà
        if (!utilisateurRepository.findByUsername("admin").isPresent()) {
            // Créer le client admin
            Client adminClient = new Client();
            adminClient.setNom("Admin");
            adminClient.setPrenom("System");
            adminClient.setEmail("admin@ega.com");
            adminClient.setDateNaissance(java.time.LocalDate.of(1990, 1, 1));
            adminClient.setSexe(Sexe.M);
            adminClient.setAdresse("System Address");
            // Numéro au format valide
            adminClient.setTelephone("+33 01 02 03 04 05");
            adminClient.setNationalite("System");
            
            adminClient = clientRepository.save(adminClient);

            // Créer l'utilisateur admin
            Utilisateur admin = new Utilisateur();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@ega.com");
            admin.setRole(Role.ROLE_ADMIN);
            admin.setClient(adminClient);
            admin.setEnabled(true);
            
            utilisateurRepository.save(admin);
            
            System.out.println("Utilisateur admin créé: admin/admin123");
        }

        // Créer un utilisateur client de test
        if (!utilisateurRepository.findByUsername("testclient").isPresent()) {
            // Créer le client test
            Client testClient = new Client();
            testClient.setNom("Client");
            testClient.setPrenom("Test");
            testClient.setEmail("client@test.com");
            testClient.setDateNaissance(java.time.LocalDate.of(1995, 5, 15));
            testClient.setSexe(Sexe.M);
            testClient.setAdresse("Test Address");
            // Numéro au format valide
            testClient.setTelephone("+33 06 07 08 09 10");
            testClient.setNationalite("Test");
            
            testClient = clientRepository.save(testClient);

            // Créer l'utilisateur test
            Utilisateur testUser = new Utilisateur();
            testUser.setUsername("testclient");
            testUser.setPassword(passwordEncoder.encode("password123"));
            testUser.setEmail("client@test.com");
            testUser.setRole(Role.ROLE_CLIENT);
            testUser.setClient(testClient);
            testUser.setEnabled(true);
            
            utilisateurRepository.save(testUser);
            
            System.out.println("Utilisateur client créé: testclient/password123");
        }

        // Créer l'administrateur Ted KOUEVI
        if (!utilisateurRepository.findByUsername("Prime").isPresent()) {
            // Vérifier que l'email n'est pas déjà utilisé
            if (utilisateurRepository.existsByEmail("tedkouevi601@gmail.com")) {
                System.out.println("⚠️ Email tedkouevi601@gmail.com déjà utilisé, impossible de créer l'admin Ted KOUEVI");
            } else {
                // Créer le client Ted KOUEVI
                Client tedClient = new Client();
                tedClient.setNom("KOUEVI");
                tedClient.setPrenom("Ted");
                tedClient.setEmail("tedkouevi601@gmail.com");
                tedClient.setDateNaissance(java.time.LocalDate.of(2004, 3, 24));
                tedClient.setSexe(Sexe.M);
                tedClient.setAdresse("Adresse Administrateur");
                tedClient.setTelephone("+228 90 00 00 00");
                tedClient.setNationalite("Togolaise");
                tedClient.setActif(true);
                
                tedClient = clientRepository.save(tedClient);

                // Créer l'utilisateur admin Ted
                Utilisateur tedAdmin = new Utilisateur();
                tedAdmin.setUsername("Prime");
                tedAdmin.setPassword(passwordEncoder.encode("feiderusprime"));
                tedAdmin.setEmail("tedkouevi601@gmail.com");
                tedAdmin.setRole(Role.ROLE_ADMIN);
                tedAdmin.setClient(tedClient);
                tedAdmin.setEnabled(true);
                
                utilisateurRepository.save(tedAdmin);
                
                System.out.println("✅ Administrateur Ted KOUEVI créé: Prime/feiderusprime");
            }
        }
    }
}
