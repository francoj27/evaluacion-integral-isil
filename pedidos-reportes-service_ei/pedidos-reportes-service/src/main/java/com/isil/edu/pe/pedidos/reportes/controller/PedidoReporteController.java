package com.isil.edu.pe.pedidos.reportes.controller;

import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoResponse;
import com.isil.edu.pe.pedidos.reportes.controller.dto.ProductoVendidoDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.ResumenPedidosDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.ResumenRevisionesDto;
import com.isil.edu.pe.pedidos.reportes.service.PedidoReporteService;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoReporteController {

  private final PedidoReporteService reporteService;

  public PedidoReporteController(
          PedidoReporteService reporteService) {

    this.reporteService = reporteService;
  }

  @GetMapping(
          value = "/{id}",
          produces = MediaType.APPLICATION_JSON_VALUE
  )
  public PedidoResponse obtenerPorId(@PathVariable long id) {

    return PedidoResponse.from(
            reporteService.obtenerPorId(id)
    );
  }

  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  public List<PedidoResponse> listarPedidosPorCliente(
          @RequestParam String cliente) {

    return reporteService.buscarPorCliente(cliente)
            .stream()
            .map(PedidoResponse::from)
            .toList();
  }

  @GetMapping(
          value = "/estadisticas/resumen",
          produces = MediaType.APPLICATION_JSON_VALUE
  )
  public ResponseEntity<ResumenPedidosDto> obtenerResumen() {

    return ResponseEntity.ok(
            ResumenPedidosDto.from(
                    reporteService.obtenerResumen()
            )
    );
  }

  @GetMapping(
          value = "/estadisticas/productos",
          produces = MediaType.APPLICATION_JSON_VALUE
  )
  public List<ProductoVendidoDto> listarProductosMasVendidos() {

    return reporteService.listarProductosMasVendidos()
            .stream()
            .map(ProductoVendidoDto::from)
            .toList();
  }

  // NUEVO ENDPOINT: LISTADO DE REVISIONES

  @GetMapping("/revisiones")
  public List<PedidoRevisionDto> listarRevisiones(
          @RequestParam(name = "estado", required = false)
          String estado) {

    return reporteService.listarRevisiones(estado);
  }

  // NUEVO ENDPOINT: RESUMEN DE REVISIONES

  @GetMapping("/estadisticas/revisiones")
  public ResumenRevisionesDto obtenerResumenRevisiones() {

    return reporteService.obtenerResumenRevisiones();
  }
}