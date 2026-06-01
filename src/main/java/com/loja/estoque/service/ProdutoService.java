package com.loja.estoque.service;

import com.loja.estoque.model.Produto;
import com.loja.estoque.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Optional<Produto> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Produto> listar(Long categoriaId) {
        if (categoriaId == null) {
            return repository.findAll();
        }
        return repository.findByCategoriaId(categoriaId);
    }

    public Produto cadastrar(Produto produto) {
        produto.setId(null);
        return repository.save(produto);
    }

    public Produto atualizar(Long id, Produto dadosNovos) {
        Produto existente = repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        existente.setNome(dadosNovos.getNome());
        existente.setCategoria(dadosNovos.getCategoria());
        existente.setPreco(dadosNovos.getPreco());
        existente.setQuantidadeEmEstoque(dadosNovos.getQuantidadeEmEstoque());
        return repository.save(existente);
    }

    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new ProdutoNaoEncontradoException(id);
        }
        repository.deleteById(id);
    }
}
