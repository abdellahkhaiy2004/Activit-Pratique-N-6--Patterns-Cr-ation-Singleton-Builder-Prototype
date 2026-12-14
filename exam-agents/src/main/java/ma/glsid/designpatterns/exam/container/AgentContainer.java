package ma.glsid.designpatterns.exam.container;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import ma.glsid.designpatterns.exam.agent.Agent;
import ma.glsid.designpatterns.exam.agent.AgentService;
import ma.glsid.designpatterns.exam.aop.AspectWeaver;
import ma.glsid.designpatterns.exam.aop.Log;
import ma.glsid.designpatterns.exam.aop.SecuredBy;

/**
 * Conteneur d'agents en instance unique (Singleton).
 * L'instance exposée est déjà entourée des aspects techniques.
 */
public final class AgentContainer implements ContainerService {

    private static ContainerService instance;

    private final Map<String, AgentService> agents = new HashMap<String, AgentService>();

    private AgentContainer() {
    }

    /** Unique point d'accès au conteneur. */
    public static synchronized ContainerService getInstance() {
        if (instance == null) {
            instance = AspectWeaver.weave(ContainerService.class, new AgentContainer());
        }
        return instance;
    }

    @Log
    @Override
    public AgentService addAgent(String name) {
        if (agents.containsKey(name)) {
            throw new IllegalArgumentException("L'agent " + name + " existe déjà.");
        }
        AgentService agent = AspectWeaver.weave(AgentService.class, new Agent(name));
        agents.put(name, agent);
        return agent;
    }

    @Log
    @SecuredBy(roles = {"ADMIN"})
    @Override
    public void removeAgent(String name) {
        if (agents.remove(name) == null) {
            throw new NoSuchElementException("Aucun agent nommé " + name + ".");
        }
    }

    @Override
    public AgentService findAgent(String name) {
        AgentService agent = agents.get(name);
        if (agent == null) {
            throw new NoSuchElementException("Aucun agent nommé " + name + ".");
        }
        return agent;
    }

    @Override
    public Collection<AgentService> agents() {
        return Collections.unmodifiableCollection(agents.values());
    }
}
