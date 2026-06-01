package com.loja.estoque.controller;

import com.loja.estoque.service.CategoriaEmUsoException;
import com.loja.estoque.service.CategoriaNaoEncontradaException;
import com.loja.estoque.service.ProdutoNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Tratamento de exceções centralizado para todos os controllers.
 *
 * <p>Um {@code @ControllerAdvice} é o lugar correto para tratar exceções: o
 * controller cuida apenas do fluxo normal da requisição; quando um serviço
 * lança uma exceção, o Spring desvia para o método correspondente aqui,
 * independentemente de qual controller originou a chamada.
 *
 * <p>Cada handler usa {@code @ResponseStatus} para devolver o código HTTP
 * correto da RFC 9110 e renderiza uma página de erro dedicada em
 * {@code templates/error/}, expondo {@code status}, {@code mensagem} e
 * {@code path} para a view.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /** Produto/categoria inexistente → 404 Not Found + página de erro. */
    @ExceptionHandler({ProdutoNaoEncontradoException.class, CategoriaNaoEncontradaException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String naoEncontrado(RuntimeException ex,
                                HttpServletRequest request,
                                Model model) {
        model.addAttribute("status", HttpStatus.NOT_FOUND.value());
        model.addAttribute("mensagem", ex.getMessage());
        model.addAttribute("path", request.getRequestURI());
        return "error/404";
    }

    /** Excluir categoria com produtos vinculados → 409 Conflict + página de erro. */
    @ExceptionHandler(CategoriaEmUsoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String categoriaEmUso(CategoriaEmUsoException ex,
                                 HttpServletRequest request,
                                 Model model) {
        model.addAttribute("status", HttpStatus.CONFLICT.value());
        model.addAttribute("mensagem", ex.getMessage());
        model.addAttribute("path", request.getRequestURI());
        return "error/409";
    }

    /** Qualquer outra exceção não tratada → 500 Internal Server Error. */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String erroInterno(Exception ex,
                              HttpServletRequest request,
                              Model model) {
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("mensagem", ex.getMessage());
        model.addAttribute("path", request.getRequestURI());
        return "error/500";
    }
}
