package ma.glsid.designpatterns.exam.aop;

import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

/**
 * Tisse les aspects techniques autour d'un objet métier.
 * Les objets sont créés à l'exécution (agents ajoutés au conteneur), le proxy
 * est donc construit à la demande plutôt que déclaré dans un contexte Spring.
 */
public final class AspectWeaver {

    private AspectWeaver() {
    }

    public static <T> T weave(Class<T> contract, Object target) {
        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(SecurityAspect.class);
        factory.addAspect(LoggingAspect.class);
        factory.addAspect(CachingAspect.class);
        Object proxy = factory.getProxy();
        return contract.cast(proxy);
    }
}
