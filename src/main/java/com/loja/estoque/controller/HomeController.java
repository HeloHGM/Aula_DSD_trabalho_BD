package com.loja.estoque.controller;

import com.loja.estoque.model.Produto;
import com.loja.estoque.service.ProdutoService;
import com.loja.estoque.web.CookieUltimoVisto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
public class HomeController {

    private final ProdutoService produtoService;

    public HomeController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    /**
     * Página inicial. Lê o cookie "ultimoProdutoVisto" (se existir) para
     * sugerir ao usuário o último produto consultado em uma sessão anterior.
     */
    @GetMapping("/")
    public String home(HttpServletRequest request, Model model) {
        Optional<Produto> ultimoVisto = CookieUltimoVisto.ler(request)
                .flatMap(produtoService::buscarPorId);

        model.addAttribute("ultimoVisto", ultimoVisto.orElse(null));
        return "home";
    }
}
