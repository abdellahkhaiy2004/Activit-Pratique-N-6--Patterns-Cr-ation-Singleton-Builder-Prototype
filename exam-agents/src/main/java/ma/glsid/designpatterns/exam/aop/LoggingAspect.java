package ma.glsid.designpatterns.exam.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/** Journalise la durée d'exécution de chaque méthode annotée par @Log. */
@Aspect
public class LoggingAspect {

    @Around("@annotation(ma.glsid.designpatterns.exam.aop.Log)")
    public Object aroundLoggedMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        System.out.println("[LOG] début de " + method);
        try {
            return joinPoint.proceed();
        } finally {
            System.out.println("[LOG] fin de " + method
                    + " en " + (System.currentTimeMillis() - start) + " ms");
        }
    }
}
