package ma.glsid.designpatterns.exam.strategy;

import ma.glsid.designpatterns.exam.observer.AgentEvent;

/**
 * Tient un solde : le montant d'une vente est ajouté, celui d'un achat est
 * retranché.
 */
public final class ScoringStrategy implements NotificationStrategy {
    private double solde;

    @Override
    public void handle(String ownerName, AgentEvent event) {
        solde += event.getTransaction().getSignedMontant();
        System.out.printf("   [%s / scoring] solde après %s : %.2f%n",
                ownerName, event.getTransaction().getId(), solde);
    }

    public double getSolde() {
        return solde;
    }

    @Override
    public String describe() {
        return String.format("stratégie de scoring (solde = %.2f)", solde);
    }
}
