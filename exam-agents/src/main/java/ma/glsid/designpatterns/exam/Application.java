package ma.glsid.designpatterns.exam;

import ma.glsid.designpatterns.exam.demo.AgentDemo;
import ma.glsid.designpatterns.exam.demo.ContainerDemo;
import ma.glsid.designpatterns.exam.demo.TransactionDemo;

/** Enchaîne les trois démonstrations demandées par le sujet. */
public final class Application {

    private Application() {
    }

    public static void main(String[] args) {
        TransactionDemo.run();
        AgentDemo.run();
        ContainerDemo.run();
    }
}
