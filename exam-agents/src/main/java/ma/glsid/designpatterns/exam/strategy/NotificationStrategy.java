package ma.glsid.designpatterns.exam.strategy;

import ma.glsid.designpatterns.exam.observer.AgentEvent;

/**
 * Famille de traitements appliqués à une notification.
 * L'agent en choisit une au démarrage et peut en changer à l'exécution.
 */
public interface NotificationStrategy {

    void handle(String ownerName, AgentEvent event);

    String describe();
}
