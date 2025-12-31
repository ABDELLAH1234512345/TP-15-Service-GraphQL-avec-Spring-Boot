package com.example.banque_service.web;

import com.example.banque_service.entities.TypeTransaction;
import lombok.Data;

import java.time.LocalDate;

/**
 * Objet de transfert de données (DTO) pour la création de transactions.
 *
 * @author Halmaoui Abdellah
 */
@Data
public class TransactionRequest {
    private Long compteId;
    private double montant;
    private LocalDate date;
    private TypeTransaction type;
}
