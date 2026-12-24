package com.stylemanagement.style_management;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

import com.stylemanagement.dto.DetallePedidoDTO;
import com.stylemanagement.dto.PedidoDTO;
import com.stylemanagement.entity.Cliente;
import com.stylemanagement.entity.DetallePedido;
import com.stylemanagement.entity.EstadoPedido;
import com.stylemanagement.entity.PedidoPersonalizado;
import com.stylemanagement.repository.ClienteRepository;
import com.stylemanagement.repository.PedidoPersonalizadoRepository;
import com.stylemanagement.service.PedidoPersonalizadoService;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


//@Import(TestcontainersConfiguration.class)

@SpringBootTest //Carga el contexto completo de Spring Boot para realizar pruebas de integración.
@AutoConfigureMockMvc //Configura automáticamente MockMvc, permite simular peticiones HTTP a los controladores sin necesidad de levantar un servidor web real
@Testcontainers //Habilita la integración de Testcontainers con JUnit 5 para gestionar el ciclo de vida de los contenedores Docker utilizados en las pruebas
@TestPropertySource(properties = { //Permite sobrescribir o agregar propiedades de configuración específicamente para las pruebas
        "spring.jpa.properties.hibernate.generate_statistics=true"
		//habilita la generación de estadísticas de Hibernate, para evaluar el rendimiento de consultas
})
class StyleManagementApplicationTests {

	@Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PedidoPersonalizadoService pedidoService;

    @Autowired
    private PedidoPersonalizadoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics hibernateStats;

    @BeforeEach
    void prepararEstadisticas() {
        hibernateStats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        hibernateStats.setStatisticsEnabled(true);
    }

	// Requisito 1: Transacciones y Rollback
    @Test
    @DisplayName("Si falla un detalle al crear un pedido, se revierte todo (rollback)")
    void guardarPedido_cuandoFallaUnDetalle_PrecioNull_RollbackCompleto() {
        //arrenge
		long conteoInicial = pedidoRepository.count();

        DetallePedido detalleValido = new DetallePedido();
        detalleValido.setDescripcionDiseno("Diseño válido");
        detalleValido.setCantidad(1);
        detalleValido.setPrecio(new BigDecimal("10000.00"));

        //el detalle tiene precio nulo, viola el NOT NULL de PostgreSQL
        //hace que la transacción completa haga rollback
        DetallePedido detalleInvalido = new DetallePedido();
        detalleInvalido.setDescripcionDiseno("Diseño que falla");
        detalleInvalido.setCantidad(1);
        detalleInvalido.setPrecio(null);

		//act & assert
		assertThatThrownBy(() -> pedidoService.guardarPedido(
                1L,
                LocalDate.of(2026, 12, 30),
                "Prueba rollback",
                List.of(detalleValido, detalleInvalido)
        )).isInstanceOf(RuntimeException.class);

        long conteoFinal = pedidoRepository.count();
        assertThat(conteoFinal).isEqualTo(conteoInicial);
    }

	//Requisito 2: Concurrencia optimista (@Version -> HTTP 409)
	//prueba de versiones antes cambios simultaneos
    @Test
    @WithMockUser(username = "empleado", roles = "EMPLEADO")
    @DisplayName("Al modificar un pedido con una versión desactualizada, respuesta HTTP 409")
    void modificarPedido_conVersionVieja_HTTP409Conflict() throws Exception {
        //arrenge
		//pedido nuevo (version = 0)
        DetallePedido detalle = new DetallePedido();
        detalle.setDescripcionDiseno("Gorra bordada");
        detalle.setCantidad(1);
        detalle.setPrecio(new BigDecimal("6500.00"));

		//act
        PedidoPersonalizado pedido = pedidoService.guardarPedido(
                1L, 
				LocalDate.of(2026, 12, 28), 
				"Original", 
				List.of(detalle)
			);

        Long idPedido = pedido.getIdPedido();
        Long versionInicial = pedido.getVersion(); //version = 0
		
		//assert
        //empleado A modifica primero, versión = 1
        PedidoDTO reqA = new PedidoDTO(
                1L, LocalDate.of(2026, 12, 29), "Actualizado por A",
                EstadoPedido.EN_DISEÑO, versionInicial,
                List.of(new DetallePedidoDTO(null, "Gorra bordada v2", "Azul", 1, new BigDecimal("6500.00")))
        );

        mockMvc.perform(put("/api/pedidos/" + idPedido) //inserta pedido
                        .contentType(MediaType.APPLICATION_JSON) //con formato json
                        .content(objectMapper.writeValueAsString(reqA)))//mapeado con el pedido que modifico el empleado A
                .andExpect(status().isOk())//se espera HTTP 200 como OK
                .andExpect(jsonPath("$.version").value(versionInicial + 1)); //la version cambia a 1 = 0 + 1

        // Empleado B intenta guardar usando la versión vieja = 0 (debe ser 1), salta HTTP 409 Conflict
        PedidoDTO reqB = new PedidoDTO(
                1L, LocalDate.of(2026, 12, 30), "Actualizado por B",
                EstadoPedido.EN_PRODUCCIÓN, versionInicial,
                List.of(new DetallePedidoDTO(null, "Gorra bordada v3", "Roja", 1, new BigDecimal("6500.00")))
        );

        mockMvc.perform(put("/api/pedidos/" + idPedido) //inserta pedido
                        .contentType(MediaType.APPLICATION_JSON)//con formato json
                        .content(objectMapper.writeValueAsString(reqB)))//mapeado con el pedido que modifico el empleado B
                .andExpect(status().isConflict());//se espera HTTP 409 Conflict porque la versión es vieja
    }

	//Requisito 3: Paginación, filtros y no hay problema de N+1 
    @Test
    @DisplayName("Listar 1 vs 50 pedidos conserva el número de consultas SQL (sin N+1)")
    void listarPedido_Paginacion_Filtros_NoNmas1() {
		//arrenge
        Cliente cliente = clienteRepository.findById(1L).orElseThrow();

		//act
        //consulta con 1 registro por página
        hibernateStats.clear();
        Page<PedidoPersonalizado> pagina1 = pedidoService.buscarConFiltros(
                null, null, null,
                PageRequest.of(0, 1, Sort.by("fechaEntrega").ascending()));

        pagina1.getContent().forEach(p -> assertThat(p.getCliente().getNombre()).isNotBlank());
        long consultasCon1 = hibernateStats.getPrepareStatementCount();

        //añadimos 50 pedidos adicionales
        for (int i = 1; i <= 50; i++) {
            PedidoPersonalizado p = new PedidoPersonalizado();
            p.setCliente(cliente);
            p.setFechaEntrega(LocalDate.of(2026, 12, 20).plusDays(i % 10));
            p.setEstado(i % 2 == 0 ? EstadoPedido.PENDIENTE : EstadoPedido.EN_DISEÑO);
            p.setObservaciones("Pedido prueba " + i);
            p.setPrecioTotal(new BigDecimal("10000.00").add(BigDecimal.valueOf(i * 100L)));
            pedidoRepository.save(p);
        }

        //consulta con 50 registros en la página (accediendo a p.getCliente().getNombre())
        hibernateStats.clear();
        Page<PedidoPersonalizado> pagina50 = pedidoService.buscarConFiltros(
                null, null, null,
                PageRequest.of(0, 50, Sort.by("fechaEntrega").ascending()));
        
		//assert
		assertThat(pagina50.getContent()).hasSize(50);
        pagina50.getContent().forEach(p -> assertThat(p.getCliente().getNombre()).isNotBlank());
        long consultasCon50 = hibernateStats.getPrepareStatementCount();

        System.out.println("SQL con 1 registro:  " + consultasCon1);
        System.out.println("SQL con 50 registros: " + consultasCon50);

        //si hubiera N+1, con 50 registros haría ~51 consultas
        assertThat(consultasCon50).isEqualTo(consultasCon1);
        assertThat(consultasCon50).isLessThanOrEqualTo(2);

        //consulta con los 3 filtros combinados (estado + idCliente + fechaEntrega) y ordenamiento descendente por precio
        hibernateStats.clear();
        LocalDate fechaBuscada = LocalDate.of(2026, 12, 22);
        Page<PedidoPersonalizado> filtrados = pedidoService.buscarConFiltros(
                EstadoPedido.PENDIENTE,
                cliente.getIdCliente(),
                fechaBuscada,
                PageRequest.of(0, 10, Sort.by("precioTotal").descending()));

        assertThat(filtrados.getContent()).isNotEmpty();
        filtrados.getContent().forEach(p -> {
            assertThat(p.getEstado()).isEqualTo(EstadoPedido.PENDIENTE);
            assertThat(p.getCliente().getIdCliente()).isEqualTo(cliente.getIdCliente());
            assertThat(p.getFechaEntrega()).isEqualTo(fechaBuscada);
            assertThat(p.getCliente().getNombre()).isNotBlank();
        });
        assertThat(hibernateStats.getPrepareStatementCount()).isLessThanOrEqualTo(2);

        //filtro individual solo por fecha de entrega (verifica que PostgreSQL no falle con parámetros null)
        Page<PedidoPersonalizado> soloFecha = pedidoService.buscarConFiltros(
                null, null, fechaBuscada,
                PageRequest.of(0, 10, Sort.by("fechaEntrega").ascending()));
        assertThat(soloFecha.getContent()).isNotEmpty();
    }


	//Requisito 5: Autorización por roles, EMPLEADO = HTTP 403
    @Test
    @WithMockUser(username = "empleado", roles = "EMPLEADO")
    @DisplayName("EMPLEADO no puede eliminar productos y recibe HTTP 403")
    void eliminarProducto_Empleado_HTTP403() throws Exception {
        mockMvc.perform(delete("/api/productos/1")) //elimina un producto con el id 1
                .andExpect(status().isForbidden()); //se espera que el status sea HTTP 403 Forbidden, porque el usuario tiene rol EMPLEADO y no tiene permisos para eliminar productos
    }


}
