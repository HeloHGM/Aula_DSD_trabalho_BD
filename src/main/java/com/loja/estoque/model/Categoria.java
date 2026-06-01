package com.loja.estoque.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

/**
 * Categoria de produtos — lado "um" do relacionamento 1:N com {@link Produto}.
 *
 * <p>Demonstra o "relacional" do banco via ORM: uma categoria tem vários
 * produtos ({@code @OneToMany}); cada produto aponta para uma categoria
 * ({@code @ManyToOne} em {@link Produto}). No banco isso vira a tabela
 * {@code categoria} e uma chave estrangeira {@code categoria_id} na tabela
 * {@code produto}.
 */
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Column(nullable = false, unique = true, length = 60)
    private String nome;

    /**
     * Lado inverso do relacionamento. {@code mappedBy} indica que a coluna de
     * junção ({@code categoria_id}) vive na entidade {@link Produto}.
     * É LAZY por padrão — não acessar em templates fora de uma transação.
     */
    @OneToMany(mappedBy = "categoria", cascade = CascadeType.PERSIST)
    private List<Produto> produtos = new ArrayList<>();

    public Categoria() {
    }

    public Categoria(String nome) {
        this.nome = nome;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public List<Produto> getProdutos() { return produtos; }
    public void setProdutos(List<Produto> produtos) { this.produtos = produtos; }
}
