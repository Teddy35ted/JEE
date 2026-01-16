package com.project.ega_project.service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.project.ega_project.entity.Compte;
import com.project.ega_project.entity.Transaction;
import com.project.ega_project.exception.NotFoundException;
import com.project.ega_project.repository.CompteRepository;
import com.project.ega_project.repository.TransactionRepository;

@Service
public class ReleveService {
    private final TransactionRepository transactionRepository;
    private final CompteRepository compteRepository;

    public ReleveService(TransactionRepository transactionRepository, CompteRepository compteRepository) {
        this.transactionRepository = transactionRepository;
        this.compteRepository = compteRepository;
    }

    public List<Transaction> historique(String numeroIban) {
        // includes both source or destination
        return transactionRepository.findByCompteSource_NumeroCompteOrCompteDestination_NumeroCompte(numeroIban, numeroIban);
    }

    public List<Transaction> historiquePeriode(String numeroIban, LocalDateTime start, LocalDateTime end) {
        // Récupérer le compte pour obtenir son ID
        Compte compte = compteRepository.findByNumeroCompte(numeroIban)
                .orElseThrow(() -> new NotFoundException("Compte non trouvé"));
        
        Long compteId = compte.getId();
        
        // Utiliser la nouvelle méthode avec l'ID du compte
        return transactionRepository.findByCompteIdAndDateBetween(compteId, start, end);
    }

    public byte[] pdfReleve(String numeroIban, LocalDateTime start, LocalDateTime end) {
        var compte = compteRepository.findByNumeroCompte(numeroIban).orElseThrow(() -> new NotFoundException("Compte non trouvé"));
        var transactions = historiquePeriode(numeroIban, start, end);
        try {
            Document document = new Document();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, baos);
            document.open();
            
            // En-tête du relevé
            document.add(new Paragraph("RELEVE DE COMPTE BANCAIRE"));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("IBAN: " + numeroIban));
            
            if (compte.getProprietaire() != null) {
                document.add(new Paragraph("Propriétaire: " + 
                    compte.getProprietaire().getNom() + " " + 
                    compte.getProprietaire().getPrenom()));
            }
            
            document.add(new Paragraph("Type de compte: " + compte.getTypeCompte()));
            document.add(new Paragraph("Période: du " + start.toLocalDate() + " au " + end.toLocalDate()));
            document.add(new Paragraph("Solde actuel: " + compte.getSolde() + " FCFA"));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("---------------------------------------"));
            document.add(new Paragraph(" "));

            // Tableau des transactions
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 2, 2, 2, 3});
            
            // En-têtes
            table.addCell("Date");
            table.addCell("Type");
            table.addCell("Crédit");
            table.addCell("Débit");
            table.addCell("Description");
            
            // Lignes de transactions
            for (Transaction t : transactions) {
                table.addCell(String.valueOf(t.getDateTransaction().toLocalDate() + " " + 
                    t.getDateTransaction().toLocalTime().toString().substring(0, 5)));
                
                // Type de transaction
                String typeTransaction = t.getType().toString();
                if ("VIREMENT".equals(typeTransaction)) {
                    if (numeroIban.equals(t.getCompteDestination() != null ? t.getCompteDestination().getNumeroCompte() : null)) {
                        typeTransaction = "VIREMENT REÇU";
                    } else {
                        typeTransaction = "VIREMENT ENVOYÉ";
                    }
                }
                table.addCell(typeTransaction);
                
                // Crédit ou Débit
                boolean isCredit = "DEPOT".equals(t.getType().toString()) || 
                    ("VIREMENT".equals(t.getType().toString()) && 
                     numeroIban.equals(t.getCompteDestination() != null ? t.getCompteDestination().getNumeroCompte() : null));
                
                if (isCredit) {
                    table.addCell("+ " + t.getMontant() + " FCFA");
                    table.addCell("");
                } else {
                    table.addCell("");
                    table.addCell("- " + t.getMontant() + " FCFA");
                }
                
                table.addCell(t.getDescription() == null ? "" : t.getDescription());
            }
            
            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph("---------------------------------------"));
            document.add(new Paragraph("Nombre total de transactions: " + transactions.size()));
            
            document.close();
            return baos.toByteArray();
        } catch (com.itextpdf.text.DocumentException e) {
            throw new RuntimeException("Erreur génération PDF: problème de document", e);
        }
    }
}
