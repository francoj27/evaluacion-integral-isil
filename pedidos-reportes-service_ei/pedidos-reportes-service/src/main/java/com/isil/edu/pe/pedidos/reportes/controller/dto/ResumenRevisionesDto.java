package com.isil.edu.pe.pedidos.reportes.controller.dto;

public record ResumenRevisionesDto(
        long totalPedidos,
        long totalRevisados,
        long totalPendientes,
        double porcentajeRevisado
) {
}