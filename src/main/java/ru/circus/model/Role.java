package ru.circus.model;

public enum Role {
    VISITOR("Зритель"),
    CASHIER("Кассир"),
    MANAGER("Менеджер программы"),
    ADMIN("Администратор");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
