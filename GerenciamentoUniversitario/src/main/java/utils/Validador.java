package utils;

public class Validador {

    /**
     * Verifica se a string pode ser convertida para um inteiro (usado para Carga Horária, por exemplo).
     *
     * @param str String a ser testada.
     * @return true se for um inteiro válido, false caso contrário.
     */
    public static boolean isInteger(String str) {
        if (str == null) {
            return false;
        }
        try {
            // Tenta converter a string para um Integer
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            // Se a conversão falhar (não for um número válido), retorna false
            return false;
        }
    }

    /**
     * Verifica se a string pode ser convertida para um Long (usado para IDs, por exemplo).
     *
     * @param str String a ser testada.
     * @return true se for um Long válido, false caso contrário.
     */
    public static boolean isLong(String str) {
        if (str == null) {
            return false;
        }
        try {
            // Tenta converter a string para um Long
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Você pode adicionar outras validações aqui (ex: isEmail, isCpf, isNotEmpty, etc.)
}