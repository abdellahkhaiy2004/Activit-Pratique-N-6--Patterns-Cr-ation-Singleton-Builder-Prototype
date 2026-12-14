package ma.glsid.designpatterns.exam.strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ma.glsid.designpatterns.exam.model.Transaction;
import ma.glsid.designpatterns.exam.observer.AgentEvent;

/** Conserve l'historique des transactions reçues par notification. */
public final class HistoryStrategy implements NotificationStrategy {
    private final List<Transaction> history = new ArrayList<Transaction>();

    @Override
    public void handle(String ownerName, AgentEvent event) {
        history.add(event.getTransaction());
        System.out.println("   [" + ownerName + " / historique] " + history.size()
                + " transaction(s) mémorisée(s), dernière : " + event.getTransaction().getId());
    }

    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history);
    }

    @Override
    public String describe() {
        return "stratégie d'historique (" + history.size() + " transaction(s))";
    }
}
