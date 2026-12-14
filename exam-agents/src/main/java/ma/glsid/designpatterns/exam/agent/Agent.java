package ma.glsid.designpatterns.exam.agent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import ma.glsid.designpatterns.exam.aop.Cachable;
import ma.glsid.designpatterns.exam.aop.Log;
import ma.glsid.designpatterns.exam.aop.SecuredBy;
import ma.glsid.designpatterns.exam.model.Transaction;
import ma.glsid.designpatterns.exam.observer.AgentEvent;
import ma.glsid.designpatterns.exam.observer.AgentObserver;
import ma.glsid.designpatterns.exam.strategy.DefaultStrategy;
import ma.glsid.designpatterns.exam.strategy.NotificationStrategy;

/**
 * Agent identifié par son nom.
 * Il est à la fois sujet observé (il notifie ses abonnés à chaque nouvelle
 * transaction) et observateur (il traite les notifications des autres agents
 * via la stratégie courante).
 */
public class Agent implements AgentService {
    private final String name;
    private final List<Transaction> transactions = new ArrayList<Transaction>();
    private final List<AgentObserver> observers = new ArrayList<AgentObserver>();
    private NotificationStrategy strategy = new DefaultStrategy();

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

    @Log
    @SecuredBy(roles = {"TRADER", "ADMIN"})
    @Override
    public void addTransaction(Transaction transaction) {
        transactions.add(Objects.requireNonNull(transaction, "La transaction est obligatoire"));
        notifyObservers(new AgentEvent(name, transaction));
    }

    @Override
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /** Souscription : l'agent courant devient observateur de l'autre agent. */
    @Override
    public void subscribeTo(AgentService other) {
        Objects.requireNonNull(other, "L'agent observé est obligatoire").addObserver(this);
        System.out.println(name + " s'est abonné à " + other.getName());
    }

    @Override
    public void addObserver(AgentObserver observer) {
        Objects.requireNonNull(observer, "L'observateur est obligatoire");
        if (observer != this && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(AgentObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(AgentEvent event) {
        for (AgentObserver observer : new ArrayList<AgentObserver>(observers)) {
            observer.update(event);
        }
    }

    /** Traitement d'une notification : délégué à la stratégie courante. */
    @Override
    public void update(AgentEvent event) {
        strategy.handle(name, event);
    }

    @Override
    public void setStrategy(NotificationStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "La stratégie ne peut pas être null");
        System.out.println(name + " utilise désormais la " + strategy.describe());
    }

    @Override
    public NotificationStrategy getStrategy() {
        return strategy;
    }

    @Log
    @Override
    public void display() {
        System.out.println("Agent " + name + " (" + strategy.describe() + ")");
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
     * Le parcours est volontairement ralenti pour rendre visible l'effet du
     * cache posé par l'aspect technique.
     */
    @Log
    @Cachable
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

    /** Prototype : nouvel agent qui repart d'une copie des transactions. */
    @Override
    public Agent duplicate(String newName) {
        Agent copy = new Agent(newName);
        for (Transaction transaction : transactions) {
            copy.transactions.add(transaction.copy());
        }
        copy.strategy = strategy;
        return copy;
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
