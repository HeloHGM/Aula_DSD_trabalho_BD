package com.loja.estoque.controller;

import com.loja.estoque.model.Categoria;
import com.loja.estoque.service.CategoriaNaoEncontradaException;
import com.loja.estoque.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * CRUD de {@link Categoria} — o lado "um" do relacionamento 1:N com Produto.
 * Mesmo padrão do ProdutoController: PRG nos POSTs e validação com BindingResult.
 */
@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        return "categorias/lista";
    }

    @GetMapping("/nova")
    public String novaForm(Model model) {
        if (!model.containsAttribute("categoria")) {
            model.addAttribute("categoria", new Categoria());
        }
        return "categorias/form";
    }

    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("categoria") Categoria categoria,
                            BindingResult binding,
                            RedirectAttributes redirect) {
        if (categoria.getNome() != null && categoriaService.nomeJaUsado(categoria.getNome(), null)) {
            binding.rejectValue("nome", "duplicada", "Já existe uma categoria com esse nome.");
        }
        if (binding.hasErrors()) {
            return "categorias/form";
        }
        Categoria salva = categoriaService.cadastrar(categoria);
        redirect.addFlashAttribute("mensagemSucesso",
                "Categoria \"" + salva.getNome() + "\" cadastrada (ID " + salva.getId() + ").");
        return "redirect:/categorias";
    }

    @GetMapping("/{id}/editar")
    public String editarForm(@PathVariable Long id, Model model) {
        Categoria categoria = categoriaService.buscarPorId(id)
                .orElseThrow(() -> new CategoriaNaoEncontradaException(id));
        model.addAttribute("categoria", categoria);
        return "categorias/form";
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("categoria") Categoria categoria,
                            BindingResult binding,
                            RedirectAttributes redirect) {
        if (categoria.getNome() != null && categoriaService.nomeJaUsado(categoria.getNome(), id)) {
            binding.rejectValue("nome", "duplicada", "Já existe uma categoria com esse nome.");
        }
        if (binding.hasErrors()) {
            categoria.setId(id);
            return "categorias/form";
        }
        Categoria atualizada = categoriaService.atualizar(id, categoria);
        redirect.addFlashAttribute("mensagemSucesso",
                "Categoria \"" + atualizada.getNome() + "\" atualizada.");
        return "redirect:/categorias";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        // Se a categoria não existir → 404; se tiver produtos → 409 (GlobalExceptionHandler).
        categoriaService.excluir(id);
        redirect.addFlashAttribute("mensagemSucesso", "Categoria removida.");
        return "redirect:/categorias";
    }
}
