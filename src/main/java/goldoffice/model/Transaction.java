package goldoffice.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class Transaction {

    private final int id;
    private final LocalDate date;
    private final BalanceType type;
    private final Direction direction;
    private final MoneyAmount moneyAmount;
    private final String note;

    public Transaction(int id, LocalDate date, BalanceType type,
                       Direction direction, BigDecimal rawAmount, String note) {
        if (id <= 0) {
            throw new IllegalArgumentException("id must be positive");
        }
        this.id = id;
        this.date = Objects.requireNonNull(date, "date must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.direction = Objects.requireNonNull(direction, "direction must not be null");
        this.moneyAmount = new MoneyAmount(type, rawAmount);
        this.note = (note == null) ? "" : note.trim();
    }

    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public BalanceType getType() {
        return type;
    }

    public Direction getDirection() {
        return direction;
    }

    public MoneyAmount getMoneyAmount() {
        return moneyAmount;
    }

    public BigDecimal getAmount() {
        return moneyAmount.getValue();
    }

    public String getNote() {
        return note;
    }

    public Transaction withEdits(BalanceType newType, Direction newDirection,
                                 BigDecimal newRawAmount, String newNote) {
        return new Transaction(id, date, newType, newDirection, newRawAmount, newNote);
    }
}