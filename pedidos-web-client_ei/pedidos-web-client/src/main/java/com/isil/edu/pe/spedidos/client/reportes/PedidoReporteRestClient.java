package com.isil.edu.pe.spedidos.client.reportes;

import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoReporteResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ProductoVendidoResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ResumenPedidosResponse;
import com.isil.edu.pe.spedidos.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.spedidos.controller.dto.ResumenRevisionesDto;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
public class PedidoReporteRestClient implements PedidoReporteClient {

    private final RestClient restClient;
    private final String baseUrl;
    private final String gatewayUrl;

    public PedidoReporteRestClient(
            @Qualifier("pedidoReporteHttpClient") RestClient restClient,
            @Value("${pedido-reportes.api.base-url}") String baseUrl,
            @Value("${services.gateway.base-url}") String gatewayUrl) {

        this.restClient = restClient;
        this.baseUrl = baseUrl;
        this.gatewayUrl = gatewayUrl;
    }

    @Override
    public ResumenPedidosResponse obtenerResumen() {
        try {
            ResumenPedidosResponse response = restClient.get()
                    .uri(baseUrl + "/estadisticas/resumen")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(ResumenPedidosResponse.class);

            if (response == null) {
                throw new PedidoReporteNoDisponibleException(
                        "El servicio de reportes devolvió una respuesta vacía", null);
            }

            return response;

        } catch (RestClientResponseException | ResourceAccessException e) {
            throw noDisponible(e);
        }
    }

    @Override
    public List<PedidoReporteResponse> buscarPorCliente(String cliente) {

        if (cliente == null || cliente.isBlank()) {
            return List.of();
        }

        try {
            List<PedidoReporteResponse> response = restClient.get()
                    .uri(baseUrl + "?cliente={cliente}", cliente.trim())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<PedidoReporteResponse>>() {});

            return response == null ? List.of() : response;

        } catch (RestClientResponseException | ResourceAccessException e) {
            throw noDisponible(e);
        }
    }

    @Override
    public List<ProductoVendidoResponse> listarProductosMasVendidos() {

        try {
            List<ProductoVendidoResponse> response = restClient.get()
                    .uri(baseUrl + "/estadisticas/productos")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ProductoVendidoResponse>>() {});

            return response == null ? List.of() : response;

        } catch (RestClientResponseException | ResourceAccessException e) {
            throw noDisponible(e);
        }
    }

    // NUEVA FUNCIONALIDAD: LISTAR REVISIONES

    @Override
    public List<PedidoRevisionDto> listarRevisiones(String estado) {

        try {
            RestClient.RequestHeadersSpec<?> solicitud;

            if (estado == null || estado.isBlank()) {

                solicitud = restClient.get()
                        .uri(baseUrl + "/revisiones");

            } else {

                solicitud = restClient.get()
                        .uri(baseUrl + "/revisiones?estado={estado}", estado);
            }

            List<PedidoRevisionDto> response = solicitud
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<PedidoRevisionDto>>() {});

            return response == null ? List.of() : response;

        } catch (RestClientResponseException e) {

            if (e.getStatusCode().value() == 400) {
                throw new IllegalArgumentException(
                        "Estado inválido. Seleccione PENDIENTE o REVISADO.");
            }

            throw noDisponible(e);

        } catch (ResourceAccessException e) {
            throw noDisponible(e);
        }
    }

    // NUEVA FUNCIONALIDAD: RESUMEN DE REVISIONES

    @Override
    public ResumenRevisionesDto obtenerResumenRevisiones() {

        try {
            ResumenRevisionesDto response = restClient.get()
                    .uri(baseUrl + "/estadisticas/revisiones")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(ResumenRevisionesDto.class);

            if (response == null) {
                throw new PedidoReporteNoDisponibleException(
                        "No se recibió el resumen de revisiones.", null);
            }

            return response;

        } catch (RestClientResponseException | ResourceAccessException e) {
            throw noDisponible(e);
        }
    }

    // NUEVA FUNCIONALIDAD: REGISTRAR REVISION

    @Override
    public void revisarPedido(long id, String observacion) {

        try {
            restClient.post()
                    .uri(gatewayUrl + "/api/v1/pedidos/{id}/revisiones", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(Map.of("observacion",
                            observacion == null ? "" : observacion))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {

            switch (e.getStatusCode().value()) {

                case 400 -> throw new IllegalArgumentException(
                        "La observación o el ID del pedido no son válidos.");

                case 404 -> throw new IllegalArgumentException(
                        "El pedido no existe.");

                case 409 -> throw new IllegalArgumentException(
                        "El pedido ya fue revisado.");

                default -> throw noDisponible(e);
            }

        } catch (ResourceAccessException e) {

            throw new PedidoReporteNoDisponibleException(
                    "No se pudo confirmar la revisión. Consulte el estado del pedido antes de volver a intentarlo.", e);
        }
    }

    private PedidoReporteNoDisponibleException noDisponible(Exception e) {

        return new PedidoReporteNoDisponibleException(
                "El servicio solicitado no está disponible. Verifique los microservicios y el API Gateway.", e);
    }
}
