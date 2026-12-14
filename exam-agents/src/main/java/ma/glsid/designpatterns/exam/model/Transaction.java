package ma.glsid.designpatterns.exam.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

/** Transaction gérée par un agent. */
public final class Transaction {
    private final String id;
    private final Date date;
    private final double montant;
    private final TransactionType type;

    public Transaction(String id, Date date, double montant, TransactionType type) {
        this.id = Objects.requireNonNull(id, "L'identifiant est obligatoire");
        this.date = new Date(Objects.requireNonNull(date, "La date est obligatoire").getTime());
        this.montant = montant;
        this.type = Objects.requireNonNull(type, "Le type est obligatoire");
    }

    public String getId() {
        return id;
    }

    public Date getDate() {
        return new Date(date.getTime());
    }

    public double getMontant() {
        return montant;
    }

    public TransactionType getType() {
        return type;
    }

    /** Montant signé : positif pour une vente, négatif pour un achat. */
    public double getSignedMontant() {
        return type == TransactionType.VENTE ? montant : -montant;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Transaction)) {
            return false;
        }
        return id.equals(((Transaction) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        return String.format("%s [%s] %s : %.2f", id, format.format(date), type, montant);
    }
}
