package com.loja.estoque.repository;

import com.loja.estoque.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório Spring Data JPA — implementação gerada em tempo de execução.
 *
 * <p>Métodos herdados de {@link JpaRepository}:
 * <ul>
 *     <li>{@code findById(Long)}, {@code findAll()}</li>
 *     <li>{@code save(Produto)} (insert se id null, update caso contrário)</li>
 *     <li>{@code deleteById(Long)}, {@code existsById(Long)}</li>
 * </ul>
 */
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /** Query derivada: filtra produtos pelo id da categoria (navega na FK). */
    List<Produto> findByCategoriaId(Long categoriaId);

    /** Existe algum produto vinculado a esta categoria? (impede excluir categoria em uso). */
    boolean existsByCategoriaId(Long categoriaId);
}
