package ma.glsid.designpatterns.exam.strategy;

import ma.glsid.designpatterns.exam.observer.AgentEvent;

/** Stratégie utilisée tant que l'agent n'en a pas choisi une autre. */
public final class DefaultStrategy implements NotificationStrategy {

    @Override
    public void handle(String ownerName, AgentEvent event) {
        System.out.println("   [" + ownerName + " / défaut] notification reçue : " + event);
    }

    @Override
    public String describe() {
        return "stratégie par défaut";
    }
}
