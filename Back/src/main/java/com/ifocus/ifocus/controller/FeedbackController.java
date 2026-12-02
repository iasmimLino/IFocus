package com.ifocus.ifocus.controller;

import com.ifocus.ifocus.DTO.FeedbackDTO;
import com.ifocus.ifocus.service.AuthenticatedUserService;
import com.ifocus.ifocus.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private AuthenticatedUserService authenticatedUserService;

    // Restrito a ADMIN em SecurityConfig: contem mensagens de todos os usuarios.
    @GetMapping("/listar")
    public List<FeedbackDTO> Listar() {
        return feedbackService.Listar();
    }

    // O autor e sempre o usuario do token; o idUsuario enviado no corpo e ignorado.
    @PostMapping("/enviar")
    public FeedbackDTO insert(@RequestBody FeedbackDTO dto, Authentication authentication) {
        return feedbackService.insert(dto, authenticatedUserService.requireUser(authentication));
    }
}
