
package com.isil.pe.repository;

import com.isil.pe.controller.dto.PedidoRevisionDto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PedidoOperacionJdbcRepository {

  private final JdbcTemplate jdbcTemplate;

  public PedidoOperacionJdbcRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public int actualizarPrecioUnitario(long pedidoId, BigDecimal nuevoPrecioUnitario) {
    String sql = "UPDATE pedido SET precio_unitario = ? WHERE id = ?";
    return jdbcTemplate.update(sql, nuevoPrecioUnitario, pedidoId);
  }

  public int recalcularTotalPedido(long pedidoId) {
    String sql = "UPDATE pedido SET total = precio_unitario * cantidad WHERE id = ?";
    return jdbcTemplate.update(sql, pedidoId);
  }

  public boolean existePedido(long pedidoId) {
    String sql = "SELECT COUNT(*) FROM pedido WHERE id = ?";
    Integer cantidad = jdbcTemplate.queryForObject(sql, Integer.class, pedidoId);
    return cantidad != null && cantidad > 0;
  }

  public int marcarComoRevisado(long pedidoId) {
    String sql = "UPDATE pedido SET revisado = true WHERE id = ? AND revisado = false";
    return jdbcTemplate.update(sql, pedidoId);
  }

  public int insertarRevision(long pedidoId, String observacion, LocalDateTime fechaRevision) {
    String sql = """
                INSERT INTO pedido_revision
                (pedido_id, observacion, fecha_revision)
                VALUES (?, ?, ?)
                """;

    return jdbcTemplate.update(sql, pedidoId, observacion, fechaRevision);
  }

  public List<PedidoRevisionDto> listarRevisiones(Boolean revisado) {

    String sql = """
                SELECT p.id AS pedido_id,
                       p.cliente,
                       p.producto_codigo,
                       p.total,
                       p.revisado,
                       r.observacion,
                       r.fecha_revision
                FROM pedido p
                LEFT JOIN pedido_revision r
                    ON p.id = r.pedido_id
                """;

    if (revisado != null) {
      sql += " WHERE p.revisado = ?";
    }

    sql += " ORDER BY p.id DESC";

    Object[] parametros = revisado == null
            ? new Object[]{}
            : new Object[]{revisado};

    return jdbcTemplate.query(sql, (rs, rowNum) ->
            new PedidoRevisionDto(
                    rs.getLong("pedido_id"),
                    rs.getString("cliente"),
                    rs.getString("producto_codigo"),
                    rs.getBigDecimal("total"),
                    rs.getBoolean("revisado"),
                    rs.getString("observacion"),
                    rs.getObject("fecha_revision", LocalDateTime.class)
            ), parametros);
  }
}
