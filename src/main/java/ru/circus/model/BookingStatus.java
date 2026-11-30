package ru.circus.model;

public enum BookingStatus {
    NEW("Ожидает оплаты"),
    PAID("Оплачена"),
    CANCELLED("Отменена");

    private final String label;

    BookingStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
