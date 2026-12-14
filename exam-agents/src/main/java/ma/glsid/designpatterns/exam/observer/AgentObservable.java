package ma.glsid.designpatterns.exam.observer;

/** Contrat du sujet observé : gère les souscriptions des autres agents. */
public interface AgentObservable {
    void addObserver(AgentObserver observer);

    void removeObserver(AgentObserver observer);
}
