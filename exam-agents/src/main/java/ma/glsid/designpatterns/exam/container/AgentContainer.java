package ma.glsid.designpatterns.exam.container;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

import ma.glsid.designpatterns.exam.agent.Agent;
import ma.glsid.designpatterns.exam.agent.AgentService;
import ma.glsid.designpatterns.exam.aop.AspectWeaver;
import ma.glsid.designpatterns.exam.aop.Log;
import ma.glsid.designpatterns.exam.aop.SecuredBy;
import ma.glsid.designpatterns.exam.display.HDMI;
import ma.glsid.designpatterns.exam.model.Transaction;

/**
 * Conteneur d'agents en instance unique (Singleton).
 * L'instance exposée est déjà entourée des aspects techniques ; l'affichage de
 * son état est délégué aux afficheurs branchés via l'interface standard HDMI.
 */
public final class AgentContainer implements ContainerService {
    private static final Charset UTF_8 = Charset.forName("UTF-8");

    private static ContainerService instance;

    private final Map<String, AgentService> agents = new HashMap<String, AgentService>();
    private final List<HDMI> displays = new ArrayList<HDMI>();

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

    /** Prototype : ajoute une copie d'un agent existant sous un nouveau nom. */
    @Log
    @Override
    public AgentService duplicateAgent(String sourceName, String newName) {
        if (agents.containsKey(newName)) {
            throw new IllegalArgumentException("L'agent " + newName + " existe déjà.");
        }
        Agent copy = findAgent(sourceName).duplicate(newName);
        AgentService agent = AspectWeaver.weave(AgentService.class, copy);
        agents.put(newName, agent);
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

    @Override
    public void plug(HDMI display) {
        displays.add(Objects.requireNonNull(display, "L'afficheur est obligatoire"));
    }

    @Override
    public void unplug(HDMI display) {
        displays.remove(display);
    }

    @Log
    @Override
    public void displayState() {
        if (displays.isEmpty()) {
            System.out.println("Aucun afficheur n'est branché au conteneur.");
            return;
        }
        byte[] data = state().getBytes(UTF_8);
        for (HDMI display : displays) {
            display.view(data);
        }
    }

    private String state() {
        StringBuilder builder = new StringBuilder();
        builder.append("Conteneur : ").append(agents.size()).append(" agent(s)");
        for (AgentService agent : agents.values()) {
            builder.append(System.lineSeparator())
                    .append(" * ").append(agent.getName())
                    .append(" - ").append(agent.getTransactions().size()).append(" transaction(s)");
            for (Transaction transaction : agent.getTransactions()) {
                builder.append(System.lineSeparator()).append("     ").append(transaction);
            }
        }
        return builder.toString();
    }
}
