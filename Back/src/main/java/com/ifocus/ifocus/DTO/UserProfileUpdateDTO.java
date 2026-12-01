package com.ifocus.ifocus.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class UserProfileUpdateDTO {

    @Size(max = 120)
    private String nomeCompleto;

    @Email
    @Size(max = 254)
    private String email;

    @Size(max = 100)
    private String pais;

    @Size(max = 100)
    private String cidade;

    @Size(max = 100)
    private String curso;

    @Size(max = 100)
    private String campus;

    @Size(max = 50)
    private String anoSerie;

    public String getNomeCompleto() { return nomeCompleto; }
    public void setNomeCompleto(String nomeCompleto) { this.nomeCompleto = nomeCompleto; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public String getAnoSerie() { return anoSerie; }
    public void setAnoSerie(String anoSerie) { this.anoSerie = anoSerie; }
}
