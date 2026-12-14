package ma.glsid.designpatterns.exam.agent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import ma.glsid.designpatterns.exam.model.Transaction;

/** Agent identifié par son nom et responsable de ses transactions. */
public class Agent implements AgentService {
    private final String name;
    private final List<Transaction> transactions = new ArrayList<Transaction>();

    public Agent(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'agent est obligatoire.");
        }
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void addTransaction(Transaction transaction) {
        transactions.add(Objects.requireNonNull(transaction, "La transaction est obligatoire"));
    }

    @Override
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    @Override
    public void display() {
        System.out.println("Agent " + name);
        if (transactions.isEmpty()) {
            System.out.println("   aucune transaction");
            return;
        }
        for (Transaction transaction : transactions) {
            System.out.println("   " + transaction);
        }
    }

    /**
     * Transaction au montant le plus élevé.
     * Le parcours est volontairement ralenti pour rendre visible, plus tard,
     * l'effet du cache posé par l'aspect technique.
     */
    @Override
    public Transaction getBiggestTransaction() {
        pause();
        Transaction biggest = null;
        for (Transaction transaction : transactions) {
            if (biggest == null || transaction.getMontant() > biggest.getMontant()) {
                biggest = transaction;
            }
        }
        return biggest;
    }

    private static void pause() {
        try {
            Thread.sleep(150L);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public String toString() {
        return "Agent " + name + " (" + transactions.size() + " transaction(s))";
    }
}
