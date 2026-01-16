package com.project.ega_project.web;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.ega_project.entity.Transaction;
import com.project.ega_project.service.ReleveService;

@RestController
@RequestMapping("/api/releves")
@PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
public class ReleveController {
    private final ReleveService releveService;

    public ReleveController(ReleveService releveService) {
        this.releveService = releveService;
    }

    @GetMapping("/{numeroIban}/periode")
    public ResponseEntity<List<Transaction>> periode(
            @PathVariable String numeroIban,
            @RequestParam String start,
            @RequestParam String end) {
        LocalDateTime startDate = parseToLocalDateTime(start);
        LocalDateTime endDate = parseToLocalDateTime(end);
        return ResponseEntity.ok(releveService.historiquePeriode(numeroIban, startDate, endDate));
    }

    @GetMapping("/{numeroIban}/pdf")
    public ResponseEntity<byte[]> pdf(
            @PathVariable String numeroIban,
            @RequestParam String start,
            @RequestParam String end) {
        LocalDateTime startDate = parseToLocalDateTime(start);
        LocalDateTime endDate = parseToLocalDateTime(end);
        byte[] pdf = releveService.pdfReleve(numeroIban, startDate, endDate);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=releve-" + numeroIban + ".pdf")
                .body(pdf);
    }

    /**
     * Convertit une chaîne ISO 8601 (format JavaScript toISOString) en LocalDateTime
     * On parse l'Instant et on le convertit en LocalDateTime dans le fuseau UTC
     * pour éviter les problèmes de décalage horaire
     */
    private LocalDateTime parseToLocalDateTime(String isoString) {
        // Parse l'instant UTC
        Instant instant = Instant.parse(isoString);
        // Convertir en LocalDateTime en gardant les mêmes valeurs (pas de conversion de fuseau)
        return LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
    }
}
