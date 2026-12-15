
package com.isil.pe.controller;

import com.isil.pe.controller.dto.CrearPedidoRequest;
import com.isil.pe.controller.dto.PedidoDto;
import com.isil.pe.controller.dto.PedidoRevisionDto;
import com.isil.pe.controller.dto.RevisionRequest;
import com.isil.pe.controller.dto.RevisionResponse;
import com.isil.pe.service.PedidoService;
import com.isil.pe.service.PedidoTransaccionService;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoApiController {

  private final PedidoService service;
  private final PedidoTransaccionService transaccionService;

  public PedidoApiController(
          PedidoService service,
          PedidoTransaccionService transaccionService) {

    this.service = service;
    this.transaccionService = transaccionService;
  }

  @GetMapping
  public List<PedidoDto> listar() {
    return service.listarPedidos()
            .stream()
            .map(PedidoDto::from)
            .toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PedidoDto crear(@RequestBody CrearPedidoRequest r) {

    return PedidoDto.from(
            service.registrarPedido(
                    r.cliente(),
                    r.productoCodigo(),
                    r.cantidad()
            )
    );
  }

  @PostMapping("/{id}/revisiones")
  @ResponseStatus(HttpStatus.CREATED)
  public RevisionResponse revisar(
          @PathVariable long id,
          @RequestBody RevisionRequest request) {

    LocalDateTime fechaRevision =
            transaccionService.revisarPedido(
                    id,
                    request.observacion()
            );

    return new RevisionResponse(
            id,
            true,
            request.observacion().trim(),
            fechaRevision
    );
  }

  @GetMapping("/revisiones")
  public List<PedidoRevisionDto> listarRevisiones(
          @RequestParam(name = "estado", required = false) String estado) {

    return transaccionService.listarRevisiones(estado);
  }
}
