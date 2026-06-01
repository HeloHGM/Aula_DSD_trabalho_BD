package com.loja.estoque.repository;

import com.loja.estoque.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositório JPA da {@link Categoria}. O Spring Data implementa em runtime
 * os métodos de CRUD ({@code save}, {@code findById}, {@code findAll},
 * {@code deleteById}, ...).
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    /** Usado para impedir nomes de categoria duplicados (constraint unique). */
    Optional<Categoria> findByNomeIgnoreCase(String nome);
}
