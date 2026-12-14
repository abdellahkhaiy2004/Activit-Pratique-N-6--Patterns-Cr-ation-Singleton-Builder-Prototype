package ma.glsid.designpatterns.exam.security;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Annuaire des utilisateurs et session courante de l'application.
 * L'aspect de sécurité s'appuie uniquement sur cette classe.
 */
public final class SecurityContext {
    private static final Map<String, String> PASSWORDS = new HashMap<String, String>();
    private static final Map<String, Set<String>> ROLES = new HashMap<String, Set<String>>();

    private static String currentUser;
    private static Set<String> currentRoles = Collections.emptySet();

    static {
        register("root", "1234", "ADMIN", "TRADER");
        register("alice", "alice", "TRADER");
        register("guest", "guest");
    }

    private SecurityContext() {
    }

    public static void register(String username, String password, String... roles) {
        PASSWORDS.put(username, password);
        ROLES.put(username, Collections.unmodifiableSet(new HashSet<String>(Arrays.asList(roles))));
    }

    /** Ouvre une session ; lève une exception si le couple est inconnu. */
    public static void authenticate(String username, String password) {
        String expected = PASSWORDS.get(username);
        if (expected == null || !expected.equals(password)) {
            throw new SecurityException("Authentification refusée pour " + username + ".");
        }
        currentUser = username;
        currentRoles = ROLES.get(username);
        System.out.println("[SECURITE] utilisateur connecté : " + username + " " + currentRoles);
    }

    public static void logout() {
        currentUser = null;
        currentRoles = Collections.emptySet();
    }

    public static String currentUser() {
        return currentUser;
    }

    public static Set<String> currentRoles() {
        return currentRoles;
    }

    public static boolean hasRole(String role) {
        return currentRoles.contains(role);
    }
}
