package ma.glsid.designpatterns.exam.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

/**
 * Transaction immuable.
 * La création passe obligatoirement par le Builder et la duplication par le
 * Prototype, de manière à ne jamais exposer un objet à moitié construit.
 */
public final class Transaction {
    private final String id;
    private final Date date;
    private final double montant;
    private final TransactionType type;

    private Transaction(Builder builder) {
        this.id = builder.id;
        this.date = builder.date;
        this.montant = builder.montant;
        this.type = builder.type;
    }

    /** Point d'entrée du pattern Builder. */
    public static Builder builder() {
        return new Builder();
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

    /** Prototype : copie conforme de la transaction courante. */
    public Transaction copy() {
        return toBuilder().build();
    }

    /** Prototype paramétrable : repart des valeurs courantes puis les ajuste. */
    public Builder toBuilder() {
        return new Builder()
                .id(id)
                .date(date)
                .montant(montant)
                .type(type);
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

    /** Construit pas à pas une transaction valide. */
    public static final class Builder {
        private String id;
        private Date date = new Date();
        private double montant;
        private TransactionType type = TransactionType.VENTE;

        private Builder() {
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder date(Date date) {
            this.date = new Date(Objects.requireNonNull(date, "La date ne peut pas être null").getTime());
            return this;
        }

        public Builder montant(double montant) {
            this.montant = montant;
            return this;
        }

        public Builder type(TransactionType type) {
            this.type = Objects.requireNonNull(type, "Le type ne peut pas être null");
            return this;
        }

        public Transaction build() {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalStateException("L'identifiant de la transaction est obligatoire.");
            }
            if (montant <= 0) {
                throw new IllegalStateException("Le montant doit être strictement positif.");
            }
            return new Transaction(this);
        }
    }
}
