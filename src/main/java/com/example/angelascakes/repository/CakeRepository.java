package com.example.angelascakes.repository;

import com.example.angelascakes.entity.Cake;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

public interface CakeRepository extends JpaRepository<Cake, Long> {

    // Složitější dotaz — vyhledávání podle názvu nebo příchutě, se stránkováním
    @Query("SELECT c FROM Cake c WHERE " +
            "(:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:flavorId IS NULL OR c.flavor.id = :flavorId)")
    Page<Cake> searchCakes(@Param("name") String name,
                           @Param("flavorId") Long flavorId,
                           Pageable pageable);

    boolean existsByFlavorId(Long flavorId);
    boolean existsByDecorationsId(Long decorationId);
}