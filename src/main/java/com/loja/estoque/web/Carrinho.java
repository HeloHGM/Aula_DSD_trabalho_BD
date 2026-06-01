package com.loja.estoque.web;

import com.loja.estoque.model.Produto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Carrinho de compras guardado na sessão HTTP.
 *
 * <p>É um POJO simples (sem anotações do Spring): a instância é criada e
 * armazenada na {@link jakarta.servlet.http.HttpSession} pelo
 * {@code CarrinhoController}, que é o lugar correto para manipular estado de
 * sessão — a camada web. A camada de serviço continua sem estado (stateless).
 *
 * <p>Implementa {@link Serializable} porque objetos colocados em sessão podem
 * ser serializados pelo container (boa prática).
 */
public class Carrinho implements Serializable {

    private final List<Produto> itens = new ArrayList<>();

    public void adicionar(Produto produto) {
        itens.add(produto);
    }

    public void limpar() {
        itens.clear();
    }

    public List<Produto> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public int getQuantidade() {
        return itens.size();
    }

    public BigDecimal getTotal() {
        return itens.stream()
                .map(Produto::getPreco)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
