package com.loja.estoque.controller;

import com.loja.estoque.model.Categoria;
import com.loja.estoque.model.Produto;
import com.loja.estoque.service.CategoriaService;
import com.loja.estoque.service.ProdutoNaoEncontradoException;
import com.loja.estoque.service.ProdutoService;
import com.loja.estoque.web.CookieUltimoVisto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;
    private final CategoriaService categoriaService;

    public ProdutoController(ProdutoService produtoService, CategoriaService categoriaService) {
        this.produtoService = produtoService;
        this.categoriaService = categoriaService;
    }

    /** Disponibiliza a lista de categorias em todas as views deste controller
     *  (usada no filtro da listagem e no {@code <select>} dos formulários). */
    @ModelAttribute("categorias")
    public List<Categoria> categorias() {
        return categoriaService.listar();
    }

    /* ============================ READ ============================ */

    @GetMapping
    public String listar(@RequestParam(required = false) Long categoria, Model model) {
        model.addAttribute("produtos", produtoService.listar(categoria));
        model.addAttribute("categoriaFiltro", categoria);
        return "lista";
    }

    @GetMapping("/{id}")
    public String buscarPorId(@PathVariable Long id,
                              HttpServletRequest request,
                              HttpServletResponse response,
                              Model model) {

        model.addAttribute("userAgent", request.getHeader("User-Agent"));
        model.addAttribute("host", request.getHeader("Host"));

        Optional<Produto> produto = produtoService.buscarPorId(id);

        if (produto.isPresent()) {
            response.setStatus(HttpServletResponse.SC_OK);
            CookieUltimoVisto.gravar(response, id);
            model.addAttribute("produto", produto.get());
            model.addAttribute("statusCode", 200);
            model.addAttribute("mensagem", "Produto encontrado com sucesso!");
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("statusCode", 404);
            model.addAttribute("mensagem", "Produto com ID " + id + " não encontrado no estoque.");
        }
        return "produto";
    }

    /* ============================ CREATE ============================ */

    @GetMapping("/novo")
    public String novoForm(Model model) {
        if (!model.containsAttribute("produto")) {
            model.addAttribute("produto", new Produto());
        }
        return "novo";
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("produto") Produto produto,
                            BindingResult binding,
                            RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            return "novo";
        }
        Produto salvo = produtoService.cadastrar(produto);
        redirect.addFlashAttribute("mensagemSucesso",
                "Produto \"" + salvo.getNome() + "\" cadastrado (ID " + salvo.getId() + ").");
        return "redirect:/produtos";
    }

    /* ============================ UPDATE ============================ */

    @GetMapping("/{id}/editar")
    public String editarForm(@PathVariable Long id, Model model) {
        // Se o produto não existir, o serviço lança ProdutoNaoEncontradoException
        // e quem trata é o GlobalExceptionHandler (@ControllerAdvice) → página 404.
        Produto produto = produtoService.buscarPorId(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        model.addAttribute("produto", produto);
        return "editar";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("produto") Produto produto,
                            BindingResult binding,
                            RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            produto.setId(id);
            return "editar";
        }
        Produto atualizado = produtoService.atualizar(id, produto);
        redirect.addFlashAttribute("mensagemSucesso",
                "Produto \"" + atualizado.getNome() + "\" atualizado.");
        return "redirect:/produtos/" + id;
    }

    /* ============================ DELETE ============================ */

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        // excluir() lança ProdutoNaoEncontradoException se o id não existir;
        // o GlobalExceptionHandler trata e devolve a página 404.
        Produto produto = produtoService.buscarPorId(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        produtoService.excluir(id);
        redirect.addFlashAttribute("mensagemSucesso",
                "Produto \"" + produto.getNome() + "\" removido.");
        return "redirect:/produtos";
    }
}
