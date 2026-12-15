package com.isil.edu.pe.pedidos.reportes.service.impl;

import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.ResumenRevisionesDto;
import com.isil.edu.pe.pedidos.reportes.exception.PedidoNoEncontradoException;
import com.isil.edu.pe.pedidos.reportes.repository.PedidoReporteJdbcRepository;
import com.isil.edu.pe.pedidos.reportes.repository.projection.ResumenPedidosProjection;
import com.isil.edu.pe.pedidos.reportes.service.PedidoReporteService;
import com.isil.edu.pe.pedidos.reportes.service.domain.Pedido;
import com.isil.edu.pe.pedidos.reportes.service.domain.ProductoVendido;
import com.isil.edu.pe.pedidos.reportes.service.domain.ResumenPedidos;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoReporteServiceImpl implements PedidoReporteService {

  private final PedidoReporteJdbcRepository jdbcRepository;
  private final RestClient restClient;

  public PedidoReporteServiceImpl(
          PedidoReporteJdbcRepository jdbcRepository,
          @Value("${pedidos.api.base-url:http://localhost:8085}")
          String pedidosBaseUrl) {

    this.jdbcRepository = jdbcRepository;

    SimpleClientHttpRequestFactory factory =
            new SimpleClientHttpRequestFactory();

    factory.setConnectTimeout(2000);
    factory.setReadTimeout(5000);

    this.restClient = RestClient.builder()
            .baseUrl(pedidosBaseUrl)
            .requestFactory(factory)
            .build();
  }

  @Override
  public Pedido obtenerPorId(long id) {
    return jdbcRepository.buscarPorId(id)
            .orElseThrow(() -> new PedidoNoEncontradoException(id));
  }

  @Override
  public List<Pedido> listarTodos() {
    return jdbcRepository.listarTodos();
  }

  @Override
  public ResumenPedidos obtenerResumen() {

    ResumenPedidosProjection resumen =
            jdbcRepository.obtenerResumen();

    return new ResumenPedidos(
            resumen.totalPedidos(),
            resumen.totalUnidades(),
            resumen.importeAcumulado(),
            resumen.ticketPromedio()
    );
  }

  @Override
  public List<Pedido> buscarPorCliente(String cliente) {

    if (cliente == null || cliente.isBlank()) {
      return List.of();
    }

    return jdbcRepository.buscarPorCliente(cliente);
  }

  @Override
  public List<ProductoVendido> listarProductosMasVendidos() {

    return jdbcRepository.listarProductosMasVendidos()
            .stream()
            .map(item -> new ProductoVendido(
                    item.productoCodigo(),
                    item.productoNombre(),
                    item.totalPedidos(),
                    item.totalUnidades(),
                    item.importeAcumulado()
            ))
            .toList();
  }

  // NUEVA FUNCIONALIDAD: CONSULTAR REVISIONES

  @Override
  public List<PedidoRevisionDto> listarRevisiones(String estado) {

    if (estado != null
            && !estado.equals("PENDIENTE")
            && !estado.equals("REVISADO")) {

      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Estado inválido."
      );
    }

    try {

      List<PedidoRevisionDto> resultado = restClient.get()
              .uri(builder -> {

                builder.path("/api/v1/pedidos/revisiones");

                if (estado != null) {
                  builder.queryParam("estado", estado);
                }

                return builder.build();
              })
              .retrieve()
              .body(new ParameterizedTypeReference<
                      List<PedidoRevisionDto>>() {});

      if (resultado == null) {
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Respuesta de Pedidos no disponible."
        );
      }

      return resultado;

    } catch (HttpClientErrorException.BadRequest e) {

      throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Estado inválido."
      );

    } catch (RestClientException e) {

      throw new ResponseStatusException(
              HttpStatus.SERVICE_UNAVAILABLE,
              "Servicio de pedidos no disponible."
      );
    }
  }

  // NUEVA FUNCIONALIDAD: ESTADISTICAS

  @Override
  public ResumenRevisionesDto obtenerResumenRevisiones() {

    List<PedidoRevisionDto> pedidos = listarRevisiones(null);

    long totalPedidos = pedidos.size();

    long totalRevisados = pedidos.stream()
            .filter(PedidoRevisionDto::revisado)
            .count();

    long totalPendientes = totalPedidos - totalRevisados;

    double porcentajeRevisado = totalPedidos == 0
            ? 0.0
            : totalRevisados * 100.0 / totalPedidos;

    return new ResumenRevisionesDto(
            totalPedidos,
            totalRevisados,
            totalPendientes,
            porcentajeRevisado
    );
  }
}