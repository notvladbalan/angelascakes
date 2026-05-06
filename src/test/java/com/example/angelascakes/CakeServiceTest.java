package com.example.angelascakes;

import com.example.angelascakes.dto.CakeRequestDTO;
import com.example.angelascakes.dto.CakeResponseDTO;
import com.example.angelascakes.entity.Cake;
import com.example.angelascakes.entity.Flavor;
import com.example.angelascakes.repository.CakeRepository;
import com.example.angelascakes.repository.DecorationRepository;
import com.example.angelascakes.repository.FlavorRepository;
import com.example.angelascakes.service.CakeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CakeServiceTest {

    @Mock
    private CakeRepository cakeRepository;

    @Mock
    private FlavorRepository flavorRepository;

    @Mock
    private DecorationRepository decorationRepository;

    @InjectMocks
    private CakeService cakeService;

    @Test
    void getById_existingId_returnsCake() {
        // Arrange
        Cake cake = new Cake();
        cake.setId(1L);
        cake.setName("Čokoládový dort");
        cake.setPrice(BigDecimal.valueOf(350));

        when(cakeRepository.findById(1L)).thenReturn(Optional.of(cake));

        // Act
        CakeResponseDTO result = cakeService.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Čokoládový dort", result.getName());
        assertEquals(BigDecimal.valueOf(350), result.getPrice());
    }

    @Test
    void getById_nonExistingId_throwsException() {
        // Arrange
        when(cakeRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cakeService.getById(99L));

        assertEquals("Dort nenalezen.", exception.getMessage());
    }

    @Test
    void create_validDTO_returnsSavedCake() {
        // Arrange
        CakeRequestDTO dto = new CakeRequestDTO();
        dto.setName("Vanilkový dort");
        dto.setPrice(BigDecimal.valueOf(299));
        dto.setFlavorId(1L);

        Flavor flavor = new Flavor();
        flavor.setId(1L);
        flavor.setName("Vanilková");

        Cake savedCake = new Cake();
        savedCake.setId(1L);
        savedCake.setName("Vanilkový dort");
        savedCake.setPrice(BigDecimal.valueOf(299));
        savedCake.setFlavor(flavor);

        when(flavorRepository.findById(1L)).thenReturn(Optional.of(flavor));
        when(cakeRepository.save(any(Cake.class))).thenReturn(savedCake);

        // Act
        CakeResponseDTO result = cakeService.create(dto);

        // Assert
        assertNotNull(result);
        assertEquals("Vanilkový dort", result.getName());
        assertEquals("Vanilková", result.getFlavorName());
        verify(cakeRepository, times(1)).save(any(Cake.class));
    }

    @Test
    void delete_existingId_deletesSuccessfully() {
        // Arrange
        when(cakeRepository.existsById(1L)).thenReturn(true);

        // Act
        cakeService.delete(1L);

        // Assert
        verify(cakeRepository, times(1)).deleteById(1L);
    }

    @Test
    void delete_nonExistingId_throwsException() {
        // Arrange
        when(cakeRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cakeService.delete(99L));

        assertEquals("Dort nenalezen.", exception.getMessage());
    }
}