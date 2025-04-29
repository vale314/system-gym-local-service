package com.bmastersystemgym.system_gym_web_service.utils;

import javafx.collections.ObservableList;

public class BooleanOption {
    private final boolean value;
    private final String label;

    public BooleanOption(boolean value, String label) {
        this.value = value;
        this.label = label;
    }

    public boolean getValue() {
        return value;
    }

    @Override
    public String toString() {
        return label;
    }

    // 🔍 Función estática para buscar la opción por valor booleano
    public static BooleanOption fromValue(ObservableList<BooleanOption> items, boolean value) {
        for (BooleanOption option : items) {
            if (option.getValue() == value) {
                return option;
            }
        }
        return null;
    }
}
