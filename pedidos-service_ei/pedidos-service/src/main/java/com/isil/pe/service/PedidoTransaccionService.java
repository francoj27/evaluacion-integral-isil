
package com.isil.pe.service;

import com.isil.pe.controller.dto.PedidoRevisionDto;
import com.isil.pe.exception.PedidoException;
import com.isil.pe.repository.PedidoOperacionJdbcRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoTransaccionService {

  private final PedidoOperacionJdbcRepository pedidoOperacionJdbcRepository;
  private final TransactionTemplate transactionTemplate;

  public PedidoTransaccionService(
          PedidoOperacionJdbcRepository pedidoOperacionJdbcRepository,
          TransactionTemplate transactionTemplate) {

    this.pedidoOperacionJdbcRepository = pedidoOperacionJdbcRepository;
    this.transactionTemplate = transactionTemplate;
  }

  @Transactional
  public void actualizarPrecioUnitarioYrecalcularTotal(
          long pedidoId, BigDecimal nuevoPrecioUnitario) {

    validarEntrada(pedidoId, nuevoPrecioUnitario);

    int filasPrecio = pedidoOperacionJdbcRepository
            .actualizarPrecioUnitario(pedidoId, nuevoPrecioUnitario);

    if (filasPrecio != 1) {
      throw new PedidoException(
              "No se encontró el pedido con ID: " + pedidoId);
    }

    int filasTotal = pedidoOperacionJdbcRepository
            .recalcularTotalPedido(pedidoId);

    if (filasTotal != 1) {
      throw new PedidoException(
              "No fue posible recalcular el total del pedido.");
    }
  }

  public boolean actualizarPrecioUnitarioYrecalcularTotalProgramatico(
          long pedidoId, BigDecimal nuevoPrecioUnitario) {

    validarEntrada(pedidoId, nuevoPrecioUnitario);

    Boolean resultado = transactionTemplate.execute(status -> {

      int filasPrecio = pedidoOperacionJdbcRepository
              .actualizarPrecioUnitario(pedidoId, nuevoPrecioUnitario);

      if (filasPrecio != 1) {
        status.setRollbackOnly();
        return false;
      }

      int filasTotal = pedidoOperacionJdbcRepository
              .recalcularTotalPedido(pedidoId);

      if (filasTotal != 1) {
        status.setRollbackOnly();
        return false;
      }

      return true;
    });

    return Boolean.TRUE.equals(resultado);
  }

  @Transactional(rollbackFor = Exception.class)
  public LocalDateTime revisarPedido(long pedidoId, String observacion) {

    if (pedidoId <= 0) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "El ID del pedido debe ser mayor que cero.");
    }

    if (observacion == null || observacion.isBlank()) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "La observación no puede estar vacía.");
    }

    observacion = observacion.trim();

    if (observacion.length() > 500) {
      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "La observación no puede superar los 500 caracteres.");
    }

    if (!pedidoOperacionJdbcRepository.existePedido(pedidoId)) {
      throw new ResponseStatusException(
              HttpStatus.NOT_FOUND,
              "No existe el pedido con ID: " + pedidoId);
    }

    int filasActualizadas = pedidoOperacionJdbcRepository
            .marcarComoRevisado(pedidoId);

    if (filasActualizadas != 1) {
      throw new ResponseStatusException(
              HttpStatus.CONFLICT,
              "El pedido ya fue revisado.");
    }

    LocalDateTime fechaRevision = LocalDateTime.now().withNano(0);

    int filasInsertadas = pedidoOperacionJdbcRepository
            .insertarRevision(pedidoId, observacion, fechaRevision);

    if (filasInsertadas != 1) {
      throw new IllegalStateException(
              "No fue posible registrar la revisión.");
    }

    return fechaRevision;
  }

  @Transactional(readOnly = true)
  public List<PedidoRevisionDto> listarRevisiones(String estado) {

    if (estado == null) {
      return pedidoOperacionJdbcRepository.listarRevisiones(null);
    }

    return switch (estado) {

      case "PENDIENTE" ->
              pedidoOperacionJdbcRepository.listarRevisiones(false);

      case "REVISADO" ->
              pedidoOperacionJdbcRepository.listarRevisiones(true);

      default -> throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Estado inválido. Utilice PENDIENTE o REVISADO.");
    };
  }

  private void validarEntrada(
          long pedidoId, BigDecimal nuevoPrecioUnitario) {

    if (pedidoId <= 0) {
      throw new PedidoException(
              "El ID del pedido debe ser mayor que cero.");
    }

    if (nuevoPrecioUnitario == null
            || nuevoPrecioUnitario.signum() <= 0) {

      throw new PedidoException(
              "El precio unitario debe ser mayor que cero.");
    }
  }
}
