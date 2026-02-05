package Account;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public abstract class Card implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String cardNumber;
    protected LocalDate expirationDate;
    protected String cvv;
    protected String cardHolder;
    protected BankAccount linkedAccount;
    protected boolean active;
    protected String cardType;

    public Card(BankAccount linkedAccount, String cardHolder, String cardType) {
        this.linkedAccount = linkedAccount;
        this.cardHolder = cardHolder;
        this.cardType = cardType;
        this.active = true;
        generateCardDetails();
    }

    private void generateCardDetails() {
        Random rand = new Random();
        StringBuilder cardNum = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0 && i % 4 == 0) {
                cardNum.append(" ");
            }
            cardNum.append(rand.nextInt(10));
        }
        this.cardNumber = cardNum.toString();

        this.expirationDate = LocalDate.now().plusYears(3);

        this.cvv = String.format("%03d", rand.nextInt(1000));
    }

    public abstract boolean makePayment(double amount, String description);
    public abstract boolean withdrawFromATM(double amount);

    public String getFormattedExpirationDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
        return expirationDate.format(formatter);
    }

    public void activate() {
        this.active = true;
        System.out.println("Tarjeta activada: " + getMaskedCardNumber());
    }

    public void deactivate() {
        this.active = false;
        System.out.println("Tarjeta desactivada: " + getMaskedCardNumber());
    }

    public String getMaskedCardNumber() {
        String[] parts = cardNumber.split(" ");
        if (parts.length == 4) {
            return "**** **** **** " + parts[3];
        }
        return cardNumber;
    }

    public String getCardNumber() { return cardNumber; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public String getCvv() { return cvv; }
    public String getCardHolder() { return cardHolder; }
    public BankAccount getLinkedAccount() { return linkedAccount; }
    public boolean isActive() { return active; }
    public String getCardType() { return cardType; }

    @Override
    public String toString() {
        return cardType + " Card: " + getMaskedCardNumber() +
                " | Exp: " + getFormattedExpirationDate() +
                " | Linked to: " + linkedAccount.accountAlias;
    }
    /**
     * Cambia el estado de activación de la tarjeta.
     * @param active true para activar, false para desactivar.
     */
    public void setActive(boolean active) {
        this.active = active;
    }
}