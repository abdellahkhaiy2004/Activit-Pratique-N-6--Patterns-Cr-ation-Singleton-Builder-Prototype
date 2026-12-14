package ma.glsid.designpatterns.exam.agent;

import java.util.List;

import ma.glsid.designpatterns.exam.model.Transaction;
import ma.glsid.designpatterns.exam.observer.AgentObservable;
import ma.glsid.designpatterns.exam.observer.AgentObserver;
import ma.glsid.designpatterns.exam.strategy.NotificationStrategy;

/** Contrat de l'agent, manipulé par le reste de l'application. */
public interface AgentService extends AgentObserver, AgentObservable {

    String getName();

    void addTransaction(Transaction transaction);

    List<Transaction> getTransactions();

    void subscribeTo(AgentService other);

    void setStrategy(NotificationStrategy strategy);

    NotificationStrategy getStrategy();

    void display();

    Transaction getBiggestTransaction();
}
