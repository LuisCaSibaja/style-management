package com.stylemanagement.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stylemanagement.dto.ClienteDTO;
import com.stylemanagement.dto.ProductoDTO;
import com.stylemanagement.entity.Cliente;
import com.stylemanagement.service.ClienteService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public List<ClienteDTO> listar() {
        return clienteService.listarTodos().stream().map(this::toDTO).toList();
    }

    @GetMapping("/{id}")
    public ClienteDTO obtener(@PathVariable Long id) {
        return toDTO(clienteService.buscarClientePorId(id));
    }

    @GetMapping("/cedula/{id}")
    public List<ClienteDTO> obtenerPorCedula(@PathVariable String cedula) {
        return clienteService.buscarPorCedula(cedula).stream().map(this::toDTO).toList();
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> registrar(@Valid @RequestBody ClienteDTO clienteDTO) {
        Cliente cliente = new Cliente();
        cliente.setNombre(clienteDTO.getNombre());
        cliente.setCedula(clienteDTO.getCedula());
        cliente.setTelefono(clienteDTO.getTelefono());
        cliente.setCorreo(clienteDTO.getCorreo());

        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(clienteService.registrarCliente(cliente)));
    }
    
    // Método privado para convertir Cliente a ClienteDTO
    private ClienteDTO toDTO(Cliente cliente) {
        return new ClienteDTO(cliente.getIdCliente(), cliente.getNombre(), cliente.getCedula(), cliente.getTelefono(), cliente.getCorreo());
    }

}
