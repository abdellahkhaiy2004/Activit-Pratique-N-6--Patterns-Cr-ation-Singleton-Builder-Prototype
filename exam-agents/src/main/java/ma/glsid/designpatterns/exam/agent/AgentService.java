package ma.glsid.designpatterns.exam.agent;

import java.util.List;

import ma.glsid.designpatterns.exam.model.Transaction;

/** Contrat de l'agent, manipulé par le reste de l'application. */
public interface AgentService {

    String getName();

    void addTransaction(Transaction transaction);

    List<Transaction> getTransactions();

    void display();

    Transaction getBiggestTransaction();
}
