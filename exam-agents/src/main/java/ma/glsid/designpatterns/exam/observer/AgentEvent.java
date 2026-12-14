package ma.glsid.designpatterns.exam.observer;

import java.util.Objects;

import ma.glsid.designpatterns.exam.model.Transaction;

/** Évènement transmis aux agents abonnés lors de l'ajout d'une transaction. */
public final class AgentEvent {
    private final String agentName;
    private final Transaction transaction;

    public AgentEvent(String agentName, Transaction transaction) {
        this.agentName = Objects.requireNonNull(agentName, "Le nom de l'agent est obligatoire");
        this.transaction = Objects.requireNonNull(transaction, "La transaction est obligatoire");
    }

    public String getAgentName() {
        return agentName;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    @Override
    public String toString() {
        return "évènement de " + agentName + " -> " + transaction;
    }
}
