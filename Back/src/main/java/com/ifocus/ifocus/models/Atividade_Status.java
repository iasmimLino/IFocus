package com.ifocus.ifocus.models;

public enum Atividade_Status {
    A_FAZER,
    FAZENDO,
    FEITA;

    public boolean permiteTransicaoPara(Atividade_Status destino) {
        return destino == this
                || (this == A_FAZER && destino == FAZENDO)
                || (this == FAZENDO && (destino == A_FAZER || destino == FEITA))
                || (this == FEITA && destino == FAZENDO);
    }
}