package br.unitins.tp1.repository;
 
import java.util.List;
 
import br.unitins.tp1.model.Mesa;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
 
@ApplicationScoped
public class MesaRepository implements PanacheRepository<Mesa> {
 
    public List<Mesa> findByMaterial(String material) {
        return find("select distinct m from Mesa m join m.materiais mat where upper(mat.nome) like upper(?1)",
                "%" + material + "%").list();
    }
 
    public List<Mesa> findByModelo(String modelo) {
        return find("upper(modelo) LIKE upper(?1)", "%" + modelo + "%").list();
    }
 
    // Quantas mesas usam um determinado material (relação N:N)
    public long countByMaterial(Long materialId) {
        return getEntityManager()
                .createQuery("select count(m) from Mesa m join m.materiais mat where mat.id = :id", Long.class)
                .setParameter("id", materialId)
                .getSingleResult();
    }

    // Mesas da lista de desejos de um cliente (consulta direta, sem carregar a coleção lazy do Cliente)
    public List<Mesa> findListaDesejos(Long clienteId) {
        return find("select m from Cliente c join c.listaDesejos m where c.id = ?1 order by m.modelo", clienteId)
                .list();
    }

    // Ao excluir uma mesa, ela sai antes das listas de desejos (senão a FK de lista_desejo bloqueia o delete)
    public void removerDasListasDeDesejo(Long mesaId) {
        getEntityManager()
                .createNativeQuery("delete from lista_desejo where mesa_id = :id")
                .setParameter("id", mesaId)
                .executeUpdate();
    }

    public boolean possuiPedidos(Long mesaId) {
        return getEntityManager()
                .createQuery("select count(i) from ItemPedido i where i.mesa.id = :id", Long.class)
                .setParameter("id", mesaId)
                .getSingleResult() > 0;
    }
}