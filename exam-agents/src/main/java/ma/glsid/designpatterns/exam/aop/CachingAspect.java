package ma.glsid.designpatterns.exam.aop;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import ma.glsid.designpatterns.exam.agent.AgentService;

/**
 * Cache des méthodes annotées par @Cachable.
 * L'entrée d'un agent est invalidée dès qu'une transaction lui est ajoutée,
 * sans quoi la plus grosse transaction resterait figée.
 */
@Aspect
public class CachingAspect {
    private static final Map<String, Object> CACHE = new ConcurrentHashMap<String, Object>();

    @Around("@annotation(ma.glsid.designpatterns.exam.aop.Cachable)")
    public Object aroundCachableMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        String key = cacheKey(joinPoint);
        Object cached = CACHE.get(key);
        if (cached != null) {
            System.out.println("[CACHE] résultat servi depuis le cache : " + key);
            return cached;
        }
        Object result = joinPoint.proceed();
        if (result != null) {
            CACHE.put(key, result);
            System.out.println("[CACHE] résultat mémorisé : " + key);
        }
        return result;
    }

    @After("execution(* ma.glsid.designpatterns.exam.agent.Agent.addTransaction(..))")
    public void evictAfterWrite(JoinPoint joinPoint) {
        String owner = owner(joinPoint);
        String prefix = owner + "#";
        Iterator<String> keys = CACHE.keySet().iterator();
        boolean evicted = false;
        while (keys.hasNext()) {
            if (keys.next().startsWith(prefix)) {
                keys.remove();
                evicted = true;
            }
        }
        if (evicted) {
            System.out.println("[CACHE] cache invalidé pour " + owner);
        }
    }

    private static String cacheKey(JoinPoint joinPoint) {
        return owner(joinPoint) + "#" + joinPoint.getSignature().getName();
    }

    private static String owner(JoinPoint joinPoint) {
        Object target = joinPoint.getTarget();
        if (target instanceof AgentService) {
            return ((AgentService) target).getName();
        }
        return target.getClass().getSimpleName();
    }
}
