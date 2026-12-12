package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.ws.rs.NotFoundException;

class ListaDesejoServiceImplTest {

    private ListaDesejoServiceImpl service;
    private ClienteRepository clienteRepository;
    private MesaRepository mesaRepository;
    private MesaService mesaService;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        clienteRepository = mock(ClienteRepository.class);
        mesaRepository = mock(MesaRepository.class);
        mesaService = mock(MesaService.class);

        service = new ListaDesejoServiceImpl();
        service.clienteRepository = clienteRepository;
        service.mesaRepository = mesaRepository;
        service.mesaService = mesaService;

        cliente = new Cliente();
        cliente.setId(4L);
        when(clienteRepository.findById(4L)).thenReturn(cliente);
    }

    private Mesa mesa(Long id) {
        Mesa mesa = new Mesa();
        mesa.setId(id);
        mesa.setModelo("Mesa " + id);
        return mesa;
    }

    @Test
    @DisplayName("listar: delega a consulta ao repository com o id do cliente")
    void listar_delega() {
        List<Mesa> mesas = List.of(mesa(1L));
        when(mesaRepository.findListaDesejos(4L)).thenReturn(mesas);

        assertSame(mesas, service.listar(4L));
    }

    @Test
    @DisplayName("adicionar: coloca a mesa na lista do cliente")
    void adicionar_colocaNaLista() {
        Mesa mesa = mesa(1L);
        when(mesaService.findById(1L)).thenReturn(mesa);

        service.adicionar(4L, 1L);

        assertTrue(cliente.getListaDesejos().contains(mesa));
    }

    @Test
    @DisplayName("adicionar: a mesma mesa duas vezes fica uma vez só na lista")
    void adicionar_duasVezes_naoDuplica() {
        when(mesaService.findById(1L)).thenReturn(mesa(1L));

        service.adicionar(4L, 1L);
        service.adicionar(4L, 1L);

        assertEquals(1, cliente.getListaDesejos().size());
    }

    @Test
    @DisplayName("adicionar: mesa inexistente propaga NotFound (404) e não altera a lista")
    void adicionar_mesaInexistente_propagaNotFound() {
        when(mesaService.findById(99L)).thenThrow(new NotFoundException("Mesa não encontrada"));

        assertThrows(NotFoundException.class, () -> service.adicionar(4L, 99L));
        assertTrue(cliente.getListaDesejos().isEmpty());
    }

    @Test
    @DisplayName("adicionar: cliente inexistente lança NotFound (404)")
    void adicionar_clienteInexistente_lancaNotFound() {
        when(clienteRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.adicionar(99L, 1L));
    }

    @Test
    @DisplayName("remover: tira a mesa da lista do cliente")
    void remover_tiraDaLista() {
        cliente.getListaDesejos().add(mesa(1L));
        cliente.getListaDesejos().add(mesa(3L));

        service.remover(4L, 1L);

        assertEquals(1, cliente.getListaDesejos().size());
        assertEquals(3L, cliente.getListaDesejos().iterator().next().getId().longValue());
    }

    @Test
    @DisplayName("remover: mesa fora da lista lança NotFound (404)")
    void remover_mesaForaDaLista_lancaNotFound() {
        cliente.getListaDesejos().add(mesa(3L));

        NotFoundException erro = assertThrows(NotFoundException.class, () -> service.remover(4L, 1L));

        assertEquals("Mesa não está na lista de desejos", erro.getMessage());
        assertEquals(1, cliente.getListaDesejos().size());
    }
}
