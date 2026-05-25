package com.flowpay.api;

import com.flowpay.api.dto.DashboardSnapshot;
import com.flowpay.service.DistributionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Dashboard", description = "Monitoramento de filas, atendentes e estatísticas")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DistributionService distributionService;

    public DashboardController(DistributionService distributionService) {
        this.distributionService = distributionService;
    }

    @Operation(summary = "Snapshot do dashboard", description = "Estado atual de atendentes, filas, totais e últimos finalizados.")
    @GetMapping
    public DashboardSnapshot dashboard() {
        return distributionService.getDashboard();
    }
}
