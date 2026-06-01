package com.loja.estoque.controller;

import com.loja.estoque.web.Carrinho;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Expõe atributos comuns a todas as views (ex.: contador do carrinho no menu).
 * Lê o carrinho diretamente da sessão HTTP.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("carrinhoQuantidade")
    public int carrinhoQuantidade(HttpSession session) {
        Carrinho carrinho = (Carrinho) session.getAttribute(CarrinhoController.SESSION_CARRINHO);
        return carrinho == null ? 0 : carrinho.getQuantidade();
    }
}
