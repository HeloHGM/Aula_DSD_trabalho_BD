package com.loja.estoque.service;

/**
 * Lançada ao tentar excluir uma categoria que ainda possui produtos vinculados.
 * Representa um conflito de integridade referencial (HTTP 409 Conflict).
 */
public class CategoriaEmUsoException extends RuntimeException {
    public CategoriaEmUsoException(Long id) {
        super("A categoria " + id + " não pode ser excluída porque há produtos vinculados a ela.");
    }
}
