package ma.glsid.designpatterns.exam.demo;

import ma.glsid.designpatterns.exam.agent.Agent;
import ma.glsid.designpatterns.exam.agent.AgentService;
import ma.glsid.designpatterns.exam.aop.AspectWeaver;
import ma.glsid.designpatterns.exam.model.Transaction;
import ma.glsid.designpatterns.exam.model.TransactionType;
import ma.glsid.designpatterns.exam.security.SecurityContext;
import ma.glsid.designpatterns.exam.strategy.HistoryStrategy;
import ma.glsid.designpatterns.exam.strategy.ScoringStrategy;

/** Question 3 : souscriptions, notifications et stratégies de traitement. */
public final class AgentDemo {

    private AgentDemo() {
    }

    public static void run() {
        System.out.println();
        System.out.println("=== Agent : Observer et Strategy ===");
        SecurityContext.authenticate("alice", "alice");

        AgentService alice = AspectWeaver.weave(AgentService.class, new Agent("Alice"));
        AgentService bob = AspectWeaver.weave(AgentService.class, new Agent("Bob"));
        AgentService carl = AspectWeaver.weave(AgentService.class, new Agent("Carl"));

        bob.subscribeTo(alice);
        carl.subscribeTo(alice);

        ScoringStrategy scoring = new ScoringStrategy();
        HistoryStrategy history = new HistoryStrategy();
        bob.setStrategy(scoring);
        carl.setStrategy(history);

        alice.addTransaction(transaction("T-10", 1200, TransactionType.VENTE));
        alice.addTransaction(transaction("T-11", 500, TransactionType.ACHAT));
        alice.addTransaction(transaction("T-12", 2400, TransactionType.VENTE));

        System.out.println();
        alice.display();

        System.out.println("plus grosse transaction (calcul)  : " + alice.getBiggestTransaction());
        System.out.println("plus grosse transaction (cache)   : " + alice.getBiggestTransaction());

        alice.addTransaction(transaction("T-13", 3100, TransactionType.VENTE));
        System.out.println("plus grosse transaction (recalcul) : " + alice.getBiggestTransaction());

        System.out.println("solde de Bob    : " + scoring.getSolde());
        System.out.println("historique de Carl : " + history.getHistory().size() + " transaction(s)");

        System.out.println();
        System.out.println("changement de stratégie à l'exécution :");
        bob.setStrategy(new HistoryStrategy());
        alice.addTransaction(transaction("T-14", 90, TransactionType.ACHAT));
    }

    private static Transaction transaction(String id, double montant, TransactionType type) {
        return Transaction.builder().id(id).montant(montant).type(type).build();
    }

    public static void main(String[] args) {
        run();
    }
}
