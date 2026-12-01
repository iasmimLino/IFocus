package com.ifocus.ifocus.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PasswordChangeRequestDTO {

    @NotBlank
    private String senhaAtual;

    @NotBlank
    @Size(min = 8, max = 72)
    @Pattern(regexp = "(?s).*\\d.*", message = "A senha deve conter pelo menos um número.")
    private String novaSenha;

    public String getSenhaAtual() {
        return senhaAtual;
    }

    public void setSenhaAtual(String senhaAtual) {
        this.senhaAtual = senhaAtual;
    }

    public String getNovaSenha() {
        return novaSenha;
    }

    public void setNovaSenha(String novaSenha) {
        this.novaSenha = novaSenha;
    }
}
