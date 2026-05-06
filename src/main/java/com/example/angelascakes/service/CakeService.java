package com.example.angelascakes.service;

import com.example.angelascakes.dto.CakeRequestDTO;
import com.example.angelascakes.dto.CakeResponseDTO;
import com.example.angelascakes.entity.Cake;
import com.example.angelascakes.entity.Decoration;
import com.example.angelascakes.entity.Flavor;
import com.example.angelascakes.repository.CakeRepository;
import com.example.angelascakes.repository.DecorationRepository;
import com.example.angelascakes.repository.FlavorRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CakeService {

    private static final Logger log = LoggerFactory.getLogger(CakeService.class);

    private final CakeRepository cakeRepository;
    private final FlavorRepository flavorRepository;
    private final DecorationRepository decorationRepository;

    public Page<CakeResponseDTO> searchCakes(String name, Long flavorId, Pageable pageable) {
        return cakeRepository.searchCakes(name, flavorId, pageable)
                .map(this::toDTO);
    }

    public CakeResponseDTO getById(Long id) {
        Cake cake = cakeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dort nenalezen."));
        return toDTO(cake);
    }

    public CakeResponseDTO create(CakeRequestDTO dto) {
        Cake cake = buildCakeFromDTO(new Cake(), dto);
        Cake saved = cakeRepository.save(cake);
        log.info("Nový dort vytvořen: {}", saved.getName());
        return toDTO(saved);
    }

    public CakeResponseDTO update(Long id, CakeRequestDTO dto) {
        Cake cake = cakeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dort nenalezen."));
        buildCakeFromDTO(cake, dto);
        Cake saved = cakeRepository.save(cake);
        log.info("Dort aktualizován, id: {}", saved.getId());
        return toDTO(saved);
    }

    public void delete(Long id) {
        if (!cakeRepository.existsById(id)) {
            throw new RuntimeException("Dort nenalezen.");
        }
        cakeRepository.deleteById(id);
        log.info("Dort smazán, id: {}", id);
    }

    // Sestaví/aktualizuje Cake entitu z DTO
    private Cake buildCakeFromDTO(Cake cake, CakeRequestDTO dto) {
        cake.setName(dto.getName());
        cake.setDescription(dto.getDescription());
        cake.setImageUrl(dto.getImageUrl());
        cake.setPrice(dto.getPrice());

        // Nastavuje flavor pokud byla poskytnuta
        if (dto.getFlavorId() != null) {
            Flavor flavor = flavorRepository.findById(dto.getFlavorId())
                    .orElseThrow(() -> new RuntimeException("Příchuť nenalezena."));
            cake.setFlavor(flavor);
        }

        // Nastavuje dekorace pokud byly poskytnuty
        if (dto.getDecorationIds() != null && !dto.getDecorationIds().isEmpty()) {
            Set<Decoration> decorations = new HashSet<>(
                    decorationRepository.findAllById(dto.getDecorationIds())
            );
            cake.setDecorations(decorations);
        }

        return cake;
    }

    // Mapuje Cake entitu na response DTO
    private CakeResponseDTO toDTO(Cake cake) {
        CakeResponseDTO dto = new CakeResponseDTO();
        dto.setId(cake.getId());
        dto.setName(cake.getName());
        dto.setDescription(cake.getDescription());
        dto.setImageUrl(cake.getImageUrl());
        dto.setPrice(cake.getPrice());

        if (cake.getFlavor() != null) {
            dto.setFlavorName(cake.getFlavor().getName());
        }

        if (cake.getDecorations() != null) {
            dto.setDecorationNames(
                    cake.getDecorations().stream()
                            .map(Decoration::getName)
                            .collect(Collectors.toSet())
            );
        }

        return dto;
    }
}