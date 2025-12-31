package com.example.banque_service.repositories;

import com.example.banque_service.entities.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Interface Repository pour la gestion des entités Compte.
 *
 * @author Halmaoui Abdellah
 */
public interface CompteRepository extends JpaRepository<Compte, Long> {
    @Query("select sum(c.solde) from Compte c")
    double sumSoldes();
}
