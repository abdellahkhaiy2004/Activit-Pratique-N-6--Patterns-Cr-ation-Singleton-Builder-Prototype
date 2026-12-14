package ma.glsid.designpatterns.exam.aop;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import ma.glsid.designpatterns.exam.security.SecurityContext;

/** Contrôle les rôles de l'utilisateur connecté avant l'appel. */
@Aspect
public class SecurityAspect {

    @Before("@annotation(securedBy)")
    public void checkRoles(JoinPoint joinPoint, SecuredBy securedBy) {
        String method = joinPoint.getSignature().toShortString();
        String user = SecurityContext.currentUser();
        if (user == null) {
            throw new SecurityException("Aucun utilisateur connecté pour appeler " + method + ".");
        }
        for (String role : securedBy.roles()) {
            if (SecurityContext.hasRole(role)) {
                System.out.println("[SECURITE] " + user + " autorisé sur " + method + " via le rôle " + role);
                return;
            }
        }
        throw new SecurityException("L'utilisateur " + user + " n'a aucun des rôles "
                + Arrays.toString(securedBy.roles()) + " requis par " + method + ".");
    }
}
