package com.flowpay.api;

import com.flowpay.api.dto.CreateAttendanceRequest;
import com.flowpay.api.dto.SubjectsResponse;
import com.flowpay.domain.Attendance;
import com.flowpay.domain.TeamRoutingPolicy;
import com.flowpay.service.AttendanceNotFoundException;
import com.flowpay.service.DistributionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "Atendimentos", description = "Criação, listagem e finalização de atendimentos")
@RestController
@RequestMapping("/api/attendances")
public class AttendanceController {

    private final DistributionService distributionService;

    public AttendanceController(DistributionService distributionService) {
        this.distributionService = distributionService;
    }

    @Operation(
            summary = "Listar atendimentos (paginado)",
            description = "Lista atendimentos ordenados por data de criação (mais recente primeiro). "
                    + "Parâmetros: page (0-based), size, sort (padrão: createdAt,desc)."
    )
    @GetMapping
    public Page<Attendance> list(
            @ParameterObject
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return distributionService.listAttendances(pageable);
    }

    @Operation(summary = "Assuntos disponíveis", description = "Lista assuntos pré-definidos e orientação para outros assuntos.")
    @GetMapping("/subjects")
    public SubjectsResponse subjects() {
        return new SubjectsResponse(
                TeamRoutingPolicy.PREDEFINED_SUBJECTS,
                "Qualquer outro assunto será direcionado ao Time Outros Assuntos"
        );
    }

    @Operation(
            summary = "Criar e distribuir atendimento",
            description = "Registra o atendimento, resolve o time pelo assunto e atribui a um atendente ou enfileira."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Atendimento criado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Attendance> create(@Valid @RequestBody CreateAttendanceRequest request) {
        Attendance attendance = distributionService.createAttendance(
                request.customerName(),
                request.subject()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(attendance);
    }

    @Operation(summary = "Finalizar atendimento", description = "Encerra o atendimento e processa a fila do time.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Atendimento finalizado"),
            @ApiResponse(responseCode = "404", description = "Atendimento não encontrado", content = @Content),
            @ApiResponse(responseCode = "400", description = "Já finalizado", content = @Content)
    })
    @PostMapping("/{id}/complete")
    public Attendance complete(@PathVariable String id) {
        return distributionService.completeAttendance(id);
    }

    @ExceptionHandler(AttendanceNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(AttendanceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalStateException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
