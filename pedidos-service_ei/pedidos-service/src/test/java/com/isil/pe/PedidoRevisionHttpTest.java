
package com.isil.pe;

import com.isil.pe.controller.PedidoApiController;
import com.isil.pe.service.PedidoService;
import com.isil.pe.service.PedidoTransaccionService;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PedidoRevisionHttpTest {

    @Test
    void debeRetornar409CuandoPedidoYaFueRevisado()
            throws Exception {

        PedidoService pedidoService =
                mock(PedidoService.class);

        PedidoTransaccionService transaccionService =
                mock(PedidoTransaccionService.class);

        when(transaccionService.revisarPedido(
                1L, "Revision duplicada"))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El pedido ya fue revisado."));

        PedidoApiController controller =
                new PedidoApiController(
                        pedidoService,
                        transaccionService);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();

        mockMvc.perform(
                        post("/api/v1/pedidos/1/revisiones")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                  "observacion": "Revision duplicada"
                                }
                                """))
                .andExpect(status().isConflict());

        verify(transaccionService).revisarPedido(
                1L, "Revision duplicada");

        System.out.println(
                "PRUEBA EXITOSA: HTTP 409 - Pedido ya revisado.");
    }
}
