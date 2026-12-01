package com.ifocus.ifocus.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordResetConfirmDTO {

    @NotBlank
    @Size(max = 128)
    private String token;

    @NotBlank
    @Pattern(regexp = "^(?=.*\\d).{8,72}$", message = "A senha deve ter pelo menos 8 caracteres e 1 número.")
    private String senha;
}
