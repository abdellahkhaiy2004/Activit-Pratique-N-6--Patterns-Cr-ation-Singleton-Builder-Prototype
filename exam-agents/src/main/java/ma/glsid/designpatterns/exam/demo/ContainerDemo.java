package ma.glsid.designpatterns.exam.demo;

import java.util.NoSuchElementException;

import ma.glsid.designpatterns.exam.agent.AgentService;
import ma.glsid.designpatterns.exam.container.AgentContainer;
import ma.glsid.designpatterns.exam.container.ContainerService;
import ma.glsid.designpatterns.exam.display.ConsoleScreen;
import ma.glsid.designpatterns.exam.display.VgaProjector;
import ma.glsid.designpatterns.exam.display.VgaToHdmiAdapter;
import ma.glsid.designpatterns.exam.model.Transaction;
import ma.glsid.designpatterns.exam.model.TransactionType;
import ma.glsid.designpatterns.exam.security.SecurityContext;
import ma.glsid.designpatterns.exam.strategy.ScoringStrategy;

/** Question 4 : conteneur unique, afficheurs branchés et sécurité par rôles. */
public final class ContainerDemo {

    private ContainerDemo() {
    }

    public static void run() {
        System.out.println();
        System.out.println("=== Conteneur : Singleton, Adapter et aspects ===");
        SecurityContext.authenticate("root", "1234");

        ContainerService container = AgentContainer.getInstance();
        System.out.println("instance unique : " + (container == AgentContainer.getInstance()));

        container.plug(new ConsoleScreen());
        container.plug(new VgaToHdmiAdapter(new VgaProjector()));

        AgentService dalila = container.addAgent("Dalila");
        AgentService omar = container.addAgent("Omar");
        omar.subscribeTo(dalila);
        omar.setStrategy(new ScoringStrategy());

        dalila.addTransaction(transaction("T-20", 800, TransactionType.VENTE));
        dalila.addTransaction(transaction("T-21", 250, TransactionType.ACHAT));
        omar.addTransaction(transaction("T-22", 640, TransactionType.VENTE));

        System.out.println();
        container.displayState();

        System.out.println();
        AgentService copie = container.duplicateAgent("Dalila", "Dalila-archive");
        System.out.println("agent dupliqué : " + copie.getName()
                + " avec " + copie.getTransactions().size() + " transaction(s)");

        try {
            container.findAgent("Inconnu");
        } catch (NoSuchElementException exception) {
            System.out.println("recherche d'un agent absent : " + exception.getMessage());
        }

        System.out.println();
        SecurityContext.authenticate("guest", "guest");
        try {
            container.removeAgent("Omar");
        } catch (SecurityException exception) {
            System.out.println("suppression refusée : " + exception.getMessage());
        }

        SecurityContext.authenticate("root", "1234");
        container.removeAgent("Omar");
        System.out.println("agents restants : " + container.agents().size());
    }

    private static Transaction transaction(String id, double montant, TransactionType type) {
        return Transaction.builder().id(id).montant(montant).type(type).build();
    }

    public static void main(String[] args) {
        run();
    }
}
