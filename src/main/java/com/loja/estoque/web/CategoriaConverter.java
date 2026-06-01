package com.loja.estoque.web;

import com.loja.estoque.model.Categoria;
import com.loja.estoque.repository.CategoriaRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * Converte o id vindo do {@code <select>} do formulário (uma String) na
 * entidade {@link Categoria} correspondente.
 *
 * <p>Assim o controller pode receber direto um {@code Produto} com a
 * {@code categoria} já preenchida a partir do valor selecionado. Como é um
 * bean {@code @Component} do tipo {@link Converter}, o Spring Boot o registra
 * automaticamente no conversion service do MVC.
 */
@Component
public class CategoriaConverter implements Converter<String, Categoria> {

    private final CategoriaRepository categoriaRepository;

    public CategoriaConverter(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public Categoria convert(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return categoriaRepository.findById(Long.valueOf(id)).orElse(null);
    }
}
