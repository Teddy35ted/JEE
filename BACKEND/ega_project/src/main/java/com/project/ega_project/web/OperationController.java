package com.project.ega_project.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ega_project.dto.DepotRequest;
import com.project.ega_project.dto.RetraitRequest;
import com.project.ega_project.dto.VirementRequest;
import com.project.ega_project.entity.Transaction;
import com.project.ega_project.service.OperationService;
import com.project.ega_project.service.ReleveService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/operations")
public class OperationController {
    private final OperationService operationService;
    private final ReleveService releveService;

    public OperationController(OperationService operationService, ReleveService releveService) {
        this.operationService = operationService;
        this.releveService = releveService;
    }

    @PostMapping("/depot")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<Void> depot(@Valid @RequestBody DepotRequest req) {
        operationService.depot(req);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/retrait")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<Void> retrait(@Valid @RequestBody RetraitRequest req) {
        operationService.retrait(req);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/virement")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<Void> virement(@Valid @RequestBody VirementRequest req) {
        operationService.virement(req);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/compte/{numeroIban}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<List<Transaction>> historique(@PathVariable String numeroIban) {
        return ResponseEntity.ok(releveService.historique(numeroIban));
    }
}
