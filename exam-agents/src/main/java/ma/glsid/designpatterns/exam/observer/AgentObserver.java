package ma.glsid.designpatterns.exam.observer;

/** Contrat des agents qui souhaitent être notifiés. */
public interface AgentObserver {
    void update(AgentEvent event);
}
