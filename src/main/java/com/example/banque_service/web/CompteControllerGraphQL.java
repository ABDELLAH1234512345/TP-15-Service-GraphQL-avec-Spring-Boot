package com.example.banque_service.web;

import com.example.banque_service.entities.Compte;
import com.example.banque_service.entities.Transaction;
import com.example.banque_service.entities.TypeTransaction;
import com.example.banque_service.repositories.CompteRepository;
import com.example.banque_service.repositories.TransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

/**
 * Contrôleur GraphQL gérant les opérations sur les comptes et transactions.
 *
 * @author Halmaoui Abdellah
 */
@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {
    private CompteRepository compteRepository;
    private TransactionRepository transactionRepository;

    /**
     * Récupère la liste de tous les comptes.
     *
     * @return Liste des comptes
     */
    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll();
    }

    /**
     * Récupère un compte par son identifiant.
     *
     * @param id Identifiant du compte
     * @return Le compte trouvé
     */
    @QueryMapping
    public Compte compteById(@Argument Long id) {
        Compte compte = compteRepository.findById(id).orElse(null);
        if (compte == null)
            throw new RuntimeException(String.format("Compte %s not found", id));
        else
            return compte;
    }

    /**
     * Enregistre un nouveau compte.
     *
     * @param compte Informations du compte à créer
     * @return Le compte créé
     */
    @MutationMapping
    public Compte saveCompte(@Argument Compte compte) {
        return compteRepository.save(compte);
    }

    /**
     * Calcule les statistiques globales des soldes.
     *
     * @return Map contenant le nombre, la somme et la moyenne des soldes
     */
    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count();
        double sum = compteRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0;

        return Map.of(
                "count", count,
                "sum", sum,
                "average", average);
    }

    /**
     * Ajoute une transaction à un compte.
     *
     * @param transactionRequest Détails de la transaction
     * @return La transaction créée
     */
    @MutationMapping
    public Transaction addTransaction(@Argument(name = "transaction") TransactionRequest transactionRequest) {
        Compte compte = compteRepository.findById(transactionRequest.getCompteId())
                .orElseThrow(() -> new RuntimeException("Compte not found"));
        Transaction transaction = new Transaction();
        transaction.setMontant(transactionRequest.getMontant());
        transaction.setDate(transactionRequest.getDate());
        transaction.setType(transactionRequest.getType());
        transaction.setCompte(compte);
        return transactionRepository.save(transaction);
    }

    /**
     * Récupère les transactions liées à un compte spécifique.
     *
     * @param id Identifiant du compte
     * @return Liste des transactions du compte
     */
    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        Compte compte = compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte not found"));
        return transactionRepository.findByCompte(compte);
    }

    /**
     * Récupère toutes les transactions du système.
     *
     * @return Liste de toutes les transactions
     */
    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }

    /**
     * Calcule les statistiques des transactions (nombre, somme dépôts, somme
     * retraits).
     *
     * @return Map avec les statistiques
     */
    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = transactionRepository.count();
        Double sumDepots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        Double sumRetraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        return Map.of(
                "count", count,
                "sumDepots", sumDepots != null ? sumDepots : 0.0,
                "sumRetraits", sumRetraits != null ? sumRetraits : 0.0);
    }
}
