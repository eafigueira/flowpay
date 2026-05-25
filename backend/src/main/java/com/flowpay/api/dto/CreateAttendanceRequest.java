package com.flowpay.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Dados para registrar um novo atendimento")
public record CreateAttendanceRequest(
        @Schema(description = "Nome do cliente", example = "Maria Souza")
        @NotBlank(message = "Nome do cliente é obrigatório")
        String customerName,

        @Schema(
                description = "Assunto do atendimento",
                example = "Problemas com cartão",
                allowableValues = {"Problemas com cartão", "Contratação de empréstimo"}
        )
        @NotBlank(message = "Assunto é obrigatório")
        String subject
) {
}
