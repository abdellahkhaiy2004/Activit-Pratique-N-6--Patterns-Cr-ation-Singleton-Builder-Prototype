package ma.glsid.designpatterns.exam.demo;

import java.util.Calendar;
import java.util.Date;

import ma.glsid.designpatterns.exam.model.Transaction;
import ma.glsid.designpatterns.exam.model.TransactionType;

/** Question 2 : construction, validation et duplication d'une transaction. */
public final class TransactionDemo {

    private TransactionDemo() {
    }

    public static void run() {
        System.out.println("=== Transaction : Builder et Prototype ===");

        Transaction vente = Transaction.builder()
                .id("T-001")
                .date(day(2026, Calendar.MARCH, 12))
                .montant(1500)
                .type(TransactionType.VENTE)
                .build();
        System.out.println("transaction construite : " + vente);
        System.out.println("montant signé : " + vente.getSignedMontant());

        Transaction achat = vente.toBuilder()
                .id("T-002")
                .montant(400)
                .type(TransactionType.ACHAT)
                .build();
        System.out.println("transaction dérivée  : " + achat);
        System.out.println("montant signé : " + achat.getSignedMontant());

        Transaction copie = vente.copy();
        System.out.println("copie prototype      : " + copie);
        System.out.println("copie distincte de l'originale : " + (copie != vente));
        System.out.println("copie équivalente à l'originale : " + copie.equals(vente));

        try {
            Transaction.builder().montant(100).build();
        } catch (IllegalStateException exception) {
            System.out.println("identifiant manquant refusé : " + exception.getMessage());
        }

        try {
            Transaction.builder().id("T-003").montant(-10).build();
        } catch (IllegalStateException exception) {
            System.out.println("montant négatif refusé : " + exception.getMessage());
        }
    }

    private static Date day(int year, int month, int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, month, dayOfMonth);
        return calendar.getTime();
    }

    public static void main(String[] args) {
        run();
    }
}
