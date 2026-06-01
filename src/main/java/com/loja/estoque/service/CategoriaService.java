package com.loja.estoque.service;

import com.loja.estoque.model.Categoria;
import com.loja.estoque.repository.CategoriaRepository;
import com.loja.estoque.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Regras de negócio do CRUD de {@link Categoria} (lado "um" do 1:N).
 */
@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            ProdutoRepository produtoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Categoria> buscarPorId(Long id) {
        return categoriaRepository.findById(id);
    }

    /**
     * Já existe outra categoria com este nome? Usado para evitar duplicatas
     * (constraint unique) antes de salvar. {@code idAtual} pode ser null (criação)
     * ou o id da própria categoria sendo editada (não conta como duplicata).
     */
    @Transactional(readOnly = true)
    public boolean nomeJaUsado(String nome, Long idAtual) {
        return categoriaRepository.findByNomeIgnoreCase(nome)
                .filter(c -> !c.getId().equals(idAtual))
                .isPresent();
    }

    public Categoria cadastrar(Categoria categoria) {
        categoria.setId(null);
        return categoriaRepository.save(categoria);
    }

    public Categoria atualizar(Long id, Categoria dadosNovos) {
        Categoria existente = categoriaRepository.findById(id)
                .orElseThrow(() -> new CategoriaNaoEncontradaException(id));
        existente.setNome(dadosNovos.getNome());
        return categoriaRepository.save(existente);
    }

    public void excluir(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new CategoriaNaoEncontradaException(id);
        }
        // Não permite excluir categoria que ainda tem produtos (integridade da FK).
        if (produtoRepository.existsByCategoriaId(id)) {
            throw new CategoriaEmUsoException(id);
        }
        categoriaRepository.deleteById(id);
    }
}
