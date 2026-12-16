package br.com.checkout.frete;

public final class RegiaoCep {

    private RegiaoCep() {
    }

    public static boolean isEstadoSaoPaulo(String cepNumerico) {
        return cepNumerico.length() == 8 && (cepNumerico.charAt(0) == '0' || cepNumerico.charAt(0) == '1');
    }

    public static boolean isCapitalSaoPaulo(String cepNumerico) {
        if (cepNumerico.length() != 8) {
            return false;
        }
        int prefixo = Integer.parseInt(cepNumerico.substring(0, 5));
        return prefixo >= 1000 && prefixo <= 5999;
    }
}
