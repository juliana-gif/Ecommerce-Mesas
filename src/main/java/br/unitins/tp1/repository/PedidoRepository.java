package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PedidoRepository implements PanacheRepository<Pedido> {

    // "join fetch" carrega itens, mesas e pagamento na mesma consulta (evita LazyInitializationException no DTO)
    private static final String SELECT_COMPLETO = """
            select distinct p from Pedido p
            left join fetch p.itens i
            left join fetch i.mesa
            left join fetch p.pagamento
            """;

    public List<Pedido> findByComprador(Long usuarioId) {
        return find(SELECT_COMPLETO + " where p.comprador.id = ?1 order by p.dataPedido desc", usuarioId).list();
    }

    public List<Pedido> findAllComDetalhes() {
        return find(SELECT_COMPLETO + " order by p.dataPedido desc").list();
    }

    public List<Pedido> findByStatus(StatusPedido status) {
        return find(SELECT_COMPLETO + " where p.status = ?1 order by p.dataPedido desc", status).list();
    }

    public Pedido findByIdComDetalhes(Long id) {
        return find(SELECT_COMPLETO + " where p.id = ?1", id).firstResult();
    }
}
