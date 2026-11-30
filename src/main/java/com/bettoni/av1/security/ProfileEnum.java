package com.bettoni.av1.security;

public enum ProfileEnum {
    ROLE_ADMIN(1, "ADMIN"),
    ROLE_GESTOR_ABRIGO(2, "GESTOR_ABRIGO"),
    ROLE_CIDADAO(3, "CIDADAO");

    private final int codigo;
    private final String valor;

    ProfileEnum(int codigo, String valor) {
        this.codigo = codigo;
        this.valor = valor;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getValor() {
        return valor;
    }

    public static ProfileEnum from(String perfil) {
        if (perfil == null) {
            throw new IllegalArgumentException("Perfil não informado.");
        }

        String normalized = perfil.startsWith("ROLE_") ? perfil : "ROLE_" + perfil;
        return ProfileEnum.valueOf(normalized);
    }
}
