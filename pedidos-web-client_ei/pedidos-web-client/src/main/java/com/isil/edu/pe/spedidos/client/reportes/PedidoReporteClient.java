package com.isil.edu.pe.spedidos.client.reportes;

import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoReporteResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ProductoVendidoResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ResumenPedidosResponse;
import com.isil.edu.pe.spedidos.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.spedidos.controller.dto.ResumenRevisionesDto;

import java.util.List;

public interface PedidoReporteClient {

    ResumenPedidosResponse obtenerResumen();

    List<PedidoReporteResponse> buscarPorCliente(String cliente);

    List<ProductoVendidoResponse> listarProductosMasVendidos();

    List<PedidoRevisionDto> listarRevisiones(String estado);

    ResumenRevisionesDto obtenerResumenRevisiones();

    void revisarPedido(long id, String observacion);
}
