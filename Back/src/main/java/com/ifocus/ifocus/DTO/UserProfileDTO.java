package com.ifocus.ifocus.DTO;

import com.ifocus.ifocus.models.User;

public class UserProfileDTO {

    private final long id_user;
    private final String nomeCompleto;
    private final String email;
    private final String pais;
    private final String cidade;
    private final String curso;
    private final String campus;
    private final String anoSerie;

    public UserProfileDTO(User user) {
        this.id_user = user.getId_user();
        this.nomeCompleto = user.getNome();
        this.email = user.getEmail();
        this.pais = user.getPais();
        this.cidade = user.getCidade();
        this.curso = user.getCurso();
        this.campus = user.getCampus();
        this.anoSerie = user.getAnoSerie();
    }

    public long getId_user() { return id_user; }
    public String getNomeCompleto() { return nomeCompleto; }
    public String getEmail() { return email; }
    public String getPais() { return pais; }
    public String getCidade() { return cidade; }
    public String getCurso() { return curso; }
    public String getCampus() { return campus; }
    public String getAnoSerie() { return anoSerie; }
}
