package ma.glsid.designpatterns.exam.container;

import java.util.Collection;

import ma.glsid.designpatterns.exam.agent.AgentService;

/** Contrat du conteneur d'agents, autour duquel les aspects sont tissés. */
public interface ContainerService {

    AgentService addAgent(String name);

    void removeAgent(String name);

    AgentService findAgent(String name);

    Collection<AgentService> agents();
}
