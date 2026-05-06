package com.example.angelascakes.controller;

import com.example.angelascakes.dto.CakeRequestDTO;
import com.example.angelascakes.dto.CakeResponseDTO;
import com.example.angelascakes.service.CakeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cakes")
@RequiredArgsConstructor
public class CakeController {

    private final CakeService cakeService;

    @GetMapping
    public ResponseEntity<Page<CakeResponseDTO>> getAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long flavorId,
            Pageable pageable) {
        return ResponseEntity.ok(cakeService.searchCakes(name, flavorId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CakeResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(cakeService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CakeResponseDTO> create(@Valid @RequestBody CakeRequestDTO dto) {
        return ResponseEntity.ok(cakeService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CakeResponseDTO> update(@PathVariable Long id,
                                                  @Valid @RequestBody CakeRequestDTO dto) {
        return ResponseEntity.ok(cakeService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cakeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}