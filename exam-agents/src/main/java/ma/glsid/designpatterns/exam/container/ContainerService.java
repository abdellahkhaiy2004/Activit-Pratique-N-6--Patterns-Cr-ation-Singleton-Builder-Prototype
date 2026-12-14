package ma.glsid.designpatterns.exam.container;

import java.util.Collection;

import ma.glsid.designpatterns.exam.agent.AgentService;
import ma.glsid.designpatterns.exam.display.HDMI;

/** Contrat du conteneur d'agents, autour duquel les aspects sont tissés. */
public interface ContainerService {

    AgentService addAgent(String name);

    AgentService duplicateAgent(String sourceName, String newName);

    void removeAgent(String name);

    AgentService findAgent(String name);

    Collection<AgentService> agents();

    void plug(HDMI display);

    void unplug(HDMI display);

    void displayState();
}
