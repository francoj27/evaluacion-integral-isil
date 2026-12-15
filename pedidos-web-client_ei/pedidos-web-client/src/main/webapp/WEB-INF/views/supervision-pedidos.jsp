<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Supervisión de pedidos - ISIL</title>

    <c:url var="cssUrl" value="/assets/css/app.css"/>
    <link rel="stylesheet" href="${cssUrl}">

    <style>
        .estado-revisado {
            color: #15803d;
            font-weight: bold;
        }

        .estado-pendiente {
            color: #b45309;
            font-weight: bold;
        }

        .mensaje-exito {
            background: #dcfce7;
            color: #166534;
            padding: 15px;
            border-radius: 8px;
            margin-bottom: 15px;
        }

        .mensaje-error {
            background: #fee2e2;
            color: #991b1b;
            padding: 15px;
            border-radius: 8px;
            margin-bottom: 15px;
        }

        textarea {
            width: 100%;
            min-width: 180px;
            min-height: 65px;
            padding: 8px;
            box-sizing: border-box;
        }
    </style>
</head>

<body>

<div class="contenedor">

    <header class="cabecera">

        <div>
            <p class="eyebrow">
                Evaluación Integral - ISIL
            </p>

            <h1>Supervisión de pedidos</h1>

            <p class="subtitulo">
                Consulta y registro de revisiones mediante API Gateway.
            </p>
        </div>

        <div class="acciones-cabecera">

            <c:url var="pedidosUrl" value="/pedidos"/>

            <a href="${pedidosUrl}"
               class="boton-link boton-link-secundario">
                Volver a pedidos
            </a>

            <c:url var="reportesUrl" value="/reportes/pedidos"/>

            <a href="${reportesUrl}"
               class="boton-link boton-link-secundario">
                Reportes
            </a>

            <c:url var="logoutUrl" value="/logout"/>

            <form method="post" action="${logoutUrl}">

                <input type="hidden"
                       name="${_csrf.parameterName}"
                       value="${_csrf.token}">

                <button type="submit">
                    Cerrar sesión
                </button>

            </form>

        </div>

    </header>

    <c:if test="${not empty mensaje}">
        <div class="mensaje-exito">
            <c:out value="${mensaje}"/>
        </div>
    </c:if>

    <c:if test="${not empty error}">
        <div class="mensaje-error">
            <c:out value="${error}"/>
        </div>
    </c:if>

    <section class="tarjeta">

        <h2>Resumen de supervisión</h2>

        <div class="tabla-scroll">

            <table>

                <thead>
                <tr>
                    <th>Total pedidos</th>
                    <th>Revisados</th>
                    <th>Pendientes</th>
                    <th>Porcentaje revisado</th>
                </tr>
                </thead>

                <tbody>
                <tr>

                    <td>
                        <c:out value="${resumen.totalRevisados + resumen.totalPendientes}"/>
                    </td>

                    <td class="estado-revisado">
                        <c:out value="${resumen.totalRevisados}"/>
                    </td>

                    <td class="estado-pendiente">
                        <c:out value="${resumen.totalPendientes}"/>
                    </td>

                    <td>
                        <fmt:formatNumber
                                value="${resumen.porcentajeRevisado}"
                                minFractionDigits="2"
                                maxFractionDigits="2"/> %
                    </td>

                </tr>
                </tbody>

            </table>

        </div>

    </section>

    <section class="tarjeta">

        <h2>Filtrar pedidos por estado</h2>

        <c:url var="supervisionUrl" value="/supervision/pedidos"/>

        <form method="get" action="${supervisionUrl}">

            <label for="estado">Estado:</label>

            <select name="estado" id="estado">

                <option value=""
                    ${empty estado ? 'selected' : ''}>
                    Todos
                </option>

                <option value="PENDIENTE"
                    ${estado eq 'PENDIENTE' ? 'selected' : ''}>
                    Pendientes
                </option>

                <option value="REVISADO"
                    ${estado eq 'REVISADO' ? 'selected' : ''}>
                    Revisados
                </option>

            </select>

            <button type="submit"
                    onclick="if (!document.getElementById('estado').value) document.getElementById('estado').disabled = true;">
                Filtrar
            </button>

            <a href="${supervisionUrl}"
               class="boton-link boton-link-secundario">
                Limpiar filtro
            </a>

        </form>

    </section>

    <section class="tarjeta">

        <h2>Listado de pedidos</h2>

        <div class="tabla-scroll">

            <table>

                <thead>

                <tr>
                    <th>ID</th>
                    <th>Cliente</th>
                    <th>Producto</th>
                    <th>Total</th>
                    <th>Estado</th>
                    <th>Observación</th>
                    <th>Fecha de revisión</th>

                    <c:if test="${pageContext.request.isUserInRole('ROLE_OPERADOR')}">
                        <th>Acciones</th>
                    </c:if>

                </tr>

                </thead>

                <tbody>

                <c:forEach var="pedido" items="${pedidos}">

                    <tr>

                        <td>
                            <c:out value="${pedido.pedidoId}"/>
                        </td>

                        <td>
                            <c:out value="${pedido.cliente}"/>
                        </td>

                        <td>
                            <c:out value="${pedido.productoCodigo}"/>
                        </td>

                        <td>
                            S/
                            <fmt:formatNumber
                                    value="${pedido.total}"
                                    minFractionDigits="2"
                                    maxFractionDigits="2"/>
                        </td>

                        <td>

                            <c:choose>

                                <c:when test="${pedido.revisado}">
                                    <span class="estado-revisado">
                                        REVISADO
                                    </span>
                                </c:when>

                                <c:otherwise>
                                    <span class="estado-pendiente">
                                        PENDIENTE
                                    </span>
                                </c:otherwise>

                            </c:choose>

                        </td>

                        <td>
                            <c:out value="${pedido.observacion}"
                                   default="-"/>
                        </td>

                        <td>
                            <c:out value="${pedido.fechaRevision}"
                                   default="-"/>
                        </td>

                        <c:if test="${pageContext.request.isUserInRole('ROLE_OPERADOR')}">

                            <td>

                                <c:choose>

                                    <c:when test="${not pedido.revisado}">

                                        <c:url var="revisarUrl"
                                               value="/supervision/pedidos/${pedido.pedidoId}/revisar"/>

                                        <form method="post"
                                              action="${revisarUrl}">

                                            <input type="hidden"
                                                   name="${_csrf.parameterName}"
                                                   value="${_csrf.token}">

                                            <textarea
                                                    name="observacion"
                                                    maxlength="500"
                                                    required
                                                    placeholder="Ingrese la observación"></textarea>

                                            <button type="submit">
                                                Registrar revisión
                                            </button>

                                        </form>

                                    </c:when>

                                    <c:otherwise>
                                        Revisión registrada
                                    </c:otherwise>

                                </c:choose>

                            </td>

                        </c:if>

                    </tr>

                </c:forEach>

                <c:if test="${empty pedidos}">

                    <tr>
                        <td colspan="${pageContext.request.isUserInRole('ROLE_OPERADOR') ? 8 : 7}">
                            No se encontraron pedidos.
                        </td>
                    </tr>

                </c:if>

                </tbody>

            </table>

        </div>

    </section>

</div>

</body>
</html>
