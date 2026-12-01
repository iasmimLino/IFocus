package com.ifocus.ifocus.DTO;

import com.ifocus.ifocus.models.Materia;

public record MateriaDTO(Long id, String nome) {

    public MateriaDTO(Materia materia) {
        this(materia.getId_materia(), materia.getNome());
    }
}
