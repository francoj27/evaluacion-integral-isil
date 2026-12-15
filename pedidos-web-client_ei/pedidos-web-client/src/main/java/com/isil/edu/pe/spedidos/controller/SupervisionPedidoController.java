package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.client.reportes.PedidoReporteClient;
import com.isil.edu.pe.spedidos.client.reportes.PedidoReporteNoDisponibleException;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/supervision/pedidos")
public class SupervisionPedidoController {

    private final PedidoReporteClient pedidoReporteClient;

    public SupervisionPedidoController(
            PedidoReporteClient pedidoReporteClient) {

        this.pedidoReporteClient = pedidoReporteClient;
    }

    @GetMapping
    public String listar(
            @RequestParam(name = "estado", required = false)
            String estado,
            Model model,
            HttpServletResponse response) {

        try {

            model.addAttribute("pedidos",
                    pedidoReporteClient.listarRevisiones(estado));

            model.addAttribute("resumen",
                    pedidoReporteClient.obtenerResumenRevisiones());

            model.addAttribute("estado", estado);

            return "supervision-pedidos";

        } catch (IllegalArgumentException e) {

            response.setStatus(HttpStatus.BAD_REQUEST.value());

            model.addAttribute("error", e.getMessage());

            return "error";

        } catch (PedidoReporteNoDisponibleException e) {

            response.setStatus(
                    HttpStatus.SERVICE_UNAVAILABLE.value());

            model.addAttribute("error", e.getMessage());

            return "error";
        }
    }

    @PostMapping("/{id}/revisar")
    public String revisar(
            @PathVariable long id,
            @RequestParam("observacion") String observacion,
            RedirectAttributes redirectAttributes) {

        try {

            pedidoReporteClient.revisarPedido(id, observacion);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El pedido fue revisado correctamente.");

        } catch (IllegalArgumentException |
                 PedidoReporteNoDisponibleException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/supervision/pedidos";
    }
}
