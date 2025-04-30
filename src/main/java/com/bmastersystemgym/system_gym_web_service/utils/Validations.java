package com.bmastersystemgym.system_gym_web_service.utils;

import java.util.Arrays;

public class Validations {

    public static boolean isValidName(String name){
        return !name.isEmpty() && name.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$");
    }

    public static boolean isValidId(String id){
        return !id.isEmpty() && id.matches("^[0-9]+$");
    }

    public static boolean isValidId(Integer id){
        return id != null && id > 0 && id <= 9999;
    }

    public static boolean isValidEmail(String email){
        return !email.isEmpty() && email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean isValidPhone(String phone){
        return !phone.isEmpty() && phone.matches("^[0-9]{10}$");
    }

    public static boolean isValidDays(String days){

        String[] allowMemberships = {"1", "30", "90", "180", "360"};

        boolean allow = Arrays.asList(allowMemberships).contains(days);

        return !days.isEmpty() && allow;
    }

    public static boolean isValidPrice(String price){
        if (price == null || price.isEmpty()) {
            return false;
        }

        // Verifica que sea un número válido con o sin decimales
        if (!price.matches("^\\d+(\\.\\d{1,2})?$")) {
            return false;
        }

        try {
            double value = Double.parseDouble(price);
            return value >= 1 && value <= 100000;
        } catch (NumberFormatException e) {
            return false;
        }

    }

    public static boolean isValidBoolean(Boolean aux){
        return aux != null;
    }

    public static boolean isValidClasses(String classes){
        if (classes == null || classes.isEmpty()) {
            return false;
        }

        // Verifica que sea un número válido con o sin decimales
        if (!classes.matches("^\\d")) {
            return false;
        }

        try {
            int value = Integer.parseInt(classes);
            return value >= 1 && value <= 1000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidNote(String note) {
        return note == null || note.length() <= 250;
    }


}
