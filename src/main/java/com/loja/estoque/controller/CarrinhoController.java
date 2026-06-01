package com.loja.estoque.controller;

import com.loja.estoque.service.ProdutoService;
import com.loja.estoque.web.Carrinho;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Operações do carrinho — o estado vive na {@link HttpSession}.
 *
 * <p>SESSION é um conceito de HTTP, portanto manipulado aqui na camada web (e
 * não num bean do pacote service). O carrinho é guardado com
 * {@code session.setAttribute(...)} e recuperado com
 * {@code session.getAttribute(...)}, isolando automaticamente um usuário do
 * outro: cada navegador tem seu próprio {@code JSESSIONID} e, portanto, sua
 * própria instância de {@link Carrinho}.
 */
@Controller
@RequestMapping("/carrinho")
public class CarrinhoController {

    /** Chave do carrinho dentro da sessão. */
    static final String SESSION_CARRINHO = "carrinho";

    private final ProdutoService produtoService;

    public CarrinhoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    /** Recupera o carrinho da sessão, criando um vazio na primeira vez. */
    private Carrinho obterCarrinho(HttpSession session) {
        Carrinho carrinho = (Carrinho) session.getAttribute(SESSION_CARRINHO);
        if (carrinho == null) {
            carrinho = new Carrinho();
            session.setAttribute(SESSION_CARRINHO, carrinho);
        }
        return carrinho;
    }

    @GetMapping
    public String ver(HttpSession session, Model model) {
        model.addAttribute("carrinho", obterCarrinho(session));
        return "carrinho";
    }

    /**
     * POST: adiciona um produto ao carrinho (estado mantido na sessão).
     */
    @PostMapping("/adicionar/{id}")
    public String adicionar(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        produtoService.buscarPorId(id).ifPresentOrElse(
                produto -> {
                    obterCarrinho(session).adicionar(produto);
                    redirect.addFlashAttribute("mensagemSucesso",
                            "Produto \"" + produto.getNome() + "\" adicionado ao carrinho.");
                },
                () -> redirect.addFlashAttribute("mensagemErro",
                        "Produto " + id + " não existe.")
        );
        return "redirect:/carrinho";
    }

    @PostMapping("/limpar")
    public String limpar(HttpSession session, RedirectAttributes redirect) {
        session.removeAttribute(SESSION_CARRINHO);
        redirect.addFlashAttribute("mensagemSucesso", "Carrinho esvaziado.");
        return "redirect:/carrinho";
    }
}
