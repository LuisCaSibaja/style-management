package com.stylemanagement.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylemanagement.entity.Cliente;
import com.stylemanagement.exception.ConflictoException;
import com.stylemanagement.exception.RecursoNoEncontradoException;
import com.stylemanagement.repository.ClienteRepository;


@Service
@Transactional(readOnly = true)
public class ClienteService {
    
    private final ClienteRepository clienteRepository;  
    
    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public Cliente registrarCliente(Cliente cliente) {
        if(clienteRepository.existsByCedula(cliente.getCedula())) {
            throw new ConflictoException("Ya existe un cliente con la cédula: " + cliente.getCedula());
        }

        cliente.setIdCliente(null);
        return clienteRepository.save(cliente);
    }

    public Cliente buscarClientePorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id " + id + "."));
    }

    public List<Cliente> listarTodos(){
        return clienteRepository.findAll();
    }


    public Optional<Cliente> buscarPorCedula(String cedula) {
        return clienteRepository.findByCedula(cedula);
    }

    public boolean existePorCedula(String cedula) {
        return clienteRepository.existsByCedula(cedula);
    }
}
