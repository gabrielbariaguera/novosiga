package com.novosiga.novosiga.service;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.novosiga.novosiga.model.Produto;
import com.novosiga.novosiga.repository.ProdutoRepository;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    public Produto save(Produto produto) {
        return produtoRepository.save(produto);
    }

    public List<Produto> findAll() {
        return produtoRepository.findAll();
    }

    public void deleteById(Integer id) {
        produtoRepository.deleteById(id);
    }

    public Produto findById(Integer id) {
        return produtoRepository.findById(id).orElse(null);
    }

    public List<String> listarMarcas() {
        return produtoRepository.findAll().stream()
                .map(Produto::getMarcaProduto)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
    }

    public List<Produto> buscarComFiltros(String termo, String marca, BigDecimal precoMin, BigDecimal precoMax,
            String ordem) {
        String termoNorm = normalizar(termo);
        String marcaNorm = normalizar(marca);

        Comparator<Produto> comparator = obterComparador(ordem);

        return produtoRepository.findAll().stream()
                .filter(p -> {
                    if (termoNorm.isEmpty()) {
                        return true;
                    }
                    String desc = normalizar(p.getDescricaoProduto());
                    String m = normalizar(p.getMarcaProduto());
                    String mod = normalizar(p.getModeloProduto());
                    String idStr = p.getIdProduto() != null ? String.valueOf(p.getIdProduto()) : "";
                    return desc.contains(termoNorm)
                            || m.contains(termoNorm)
                            || mod.contains(termoNorm)
                            || idStr.equals(termoNorm);
                })
                .filter(p -> {
                    if (marcaNorm.isEmpty()) {
                        return true;
                    }
                    return normalizar(p.getMarcaProduto()).equals(marcaNorm);
                })
                .filter(p -> {
                    if (precoMin == null) {
                        return true;
                    }
                    return p.getValorProduto() != null && p.getValorProduto().compareTo(precoMin) >= 0;
                })
                .filter(p -> {
                    if (precoMax == null) {
                        return true;
                    }
                    return p.getValorProduto() != null && p.getValorProduto().compareTo(precoMax) <= 0;
                })
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    private Comparator<Produto> obterComparador(String ordem) {
        if (ordem == null || ordem.isBlank()) {
            return Comparator.comparing(Produto::getIdProduto, Comparator.nullsLast(Comparator.naturalOrder()));
        }
        switch (ordem) {
            case "menor_preco":
                return Comparator.comparing(Produto::getValorProduto, Comparator.nullsLast(Comparator.naturalOrder()));
            case "maior_preco":
                return Comparator.comparing(Produto::getValorProduto, Comparator.nullsLast(Comparator.reverseOrder()));
            case "nome_asc":
                return Comparator.comparing(
                        p -> p.getDescricaoProduto() != null ? p.getDescricaoProduto().toLowerCase(Locale.ROOT) : "");
            case "nome_desc":
                return Comparator.comparing(
                        (Produto p) -> p.getDescricaoProduto() != null ? p.getDescricaoProduto().toLowerCase(Locale.ROOT) : "")
                        .reversed();
            case "recentes":
                return Comparator.comparing(Produto::getIdProduto, Comparator.nullsLast(Comparator.reverseOrder()));
            default:
                return Comparator.comparing(Produto::getIdProduto, Comparator.nullsLast(Comparator.naturalOrder()));
        }
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String nfd = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD);
        return nfd.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").toLowerCase(Locale.ROOT);
    }
}
