package com.loja.estoque.web;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Local único para a lógica do cookie "último produto visto".
 *
 * <p>Cookie é um mecanismo da camada web (HTTP), então sua leitura e escrita
 * ficam reunidas aqui, em vez de espalhadas entre controllers. Os controllers
 * apenas chamam {@link #gravar} e {@link #ler}, usando por baixo a API Servlet
 * ({@link Cookie}, {@link HttpServletRequest#getCookies()} e
 * {@link HttpServletResponse#addCookie(Cookie)}).
 */
public final class CookieUltimoVisto {

    /** Nome do cookie gravado no navegador. */
    public static final String NOME = "ultimoProdutoVisto";

    /** Validade do cookie: 7 dias (persiste mesmo após fechar o navegador). */
    private static final int MAX_AGE_SEGUNDOS = (int) TimeUnit.DAYS.toSeconds(7);

    private CookieUltimoVisto() {
    }

    /** Grava no navegador o id do último produto visto (via Set-Cookie). */
    public static void gravar(HttpServletResponse response, Long produtoId) {
        Cookie cookie = new Cookie(NOME, produtoId.toString());
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(MAX_AGE_SEGUNDOS);
        response.addCookie(cookie);
    }

    /** Lê o id do último produto visto a partir dos cookies da requisição. */
    public static Optional<Long> ler(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(c -> NOME.equals(c.getName()))
                .findFirst()
                .map(Cookie::getValue)
                .flatMap(CookieUltimoVisto::parseLong);
    }

    private static Optional<Long> parseLong(String value) {
        try {
            return Optional.of(Long.parseLong(value));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
