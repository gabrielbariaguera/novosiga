package com.novosiga.novosiga;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import com.novosiga.novosiga.controller.CarrinhoController;
import com.novosiga.novosiga.model.Aluno;
import com.novosiga.novosiga.model.Pedido;
import com.novosiga.novosiga.model.Produto;
import com.novosiga.novosiga.repository.ProdutoRepository;
import com.novosiga.novosiga.service.CarrinhoService;
import com.novosiga.novosiga.service.PedidoService;
import com.novosiga.novosiga.service.ProdutoService;

class CarrinhoEEncontrabilidadeTest {

    private ProdutoService produtoService;
    private CarrinhoService carrinhoService;
    private CarrinhoController carrinhoController;

    private Produto notebook;
    private Produto calculadora;
    private Produto mochila;

    @BeforeEach
    void setUp() {
        notebook = new Produto(1, "Notebook Acadêmico 15\"", "Dell", "Inspiron 15",
                new BigDecimal("3500.00"), null, null, null);
        calculadora = new Produto(2, "Calculadora Científica", "Casio", "FX-82MS",
                new BigDecimal("89.90"), null, null, null);
        mochila = new Produto(3, "Mochila Universitária Impermeável", "Samsonite", "Campus Pro",
                new BigDecimal("249.50"), null, null, null);

        List<Produto> catalogo = Arrays.asList(notebook, calculadora, mochila);

        ProdutoRepository repoFalso = (ProdutoRepository) Proxy.newProxyInstance(
                ProdutoRepository.class.getClassLoader(),
                new Class<?>[]{ProdutoRepository.class},
                (proxy, method, args) -> {
                    if ("findAll".equals(method.getName())) {
                        return catalogo;
                    }
                    return null;
                });

        produtoService = new ProdutoService() {
            @Override
            public Produto findById(Integer id) {
                return catalogo.stream()
                        .filter(p -> p.getIdProduto().equals(id))
                        .findFirst()
                        .orElse(null);
            }
        };
        ReflectionTestUtils.setField(produtoService, "produtoRepository", repoFalso);

        PedidoService pedidoServiceFalso = new PedidoService() {
            @Override
            public Pedido save(Pedido pedido) {
                pedido.setIdPedido(100);
                pedido.atualizarTotal();
                return pedido;
            }
        };

        carrinhoService = new CarrinhoService();
        ReflectionTestUtils.setField(carrinhoService, "produtoService", produtoService);
        ReflectionTestUtils.setField(carrinhoService, "pedidoService", pedidoServiceFalso);

        carrinhoController = new CarrinhoController();
        ReflectionTestUtils.setField(carrinhoController, "carrinhoService", carrinhoService);
        ReflectionTestUtils.setField(carrinhoController, "produtoService", produtoService);
    }

    @Test
    void deveGerenciarItensDoCarrinhoCorretamente() {
        MockHttpSession session = new MockHttpSession();

        carrinhoService.adicionarProduto(session, notebook, 1);
        carrinhoService.adicionarProduto(session, calculadora, 2);
        carrinhoService.adicionarProduto(session, notebook, 1);

        assertEquals(4, carrinhoService.contarItens(session));
        assertEquals(2, carrinhoService.listarItens(session).size());
        assertEquals(new BigDecimal("7179.80"), carrinhoService.calcularTotal(session));

        carrinhoService.atualizarQuantidade(session, 2, 1);
        assertEquals(3, carrinhoService.contarItens(session));
        assertEquals(new BigDecimal("7089.90"), carrinhoService.calcularTotal(session));

        carrinhoService.removerProduto(session, 1);
        assertEquals(1, carrinhoService.contarItens(session));
        assertEquals(new BigDecimal("89.90"), carrinhoService.calcularTotal(session));

        carrinhoService.limpar(session);
        assertEquals(0, carrinhoService.contarItens(session));
        assertTrue(carrinhoService.listarItens(session).isEmpty());
    }

    @Test
    void deveIncrementarEDecrementarQuantidadePelosBotoesDoCarrinho() {
        MockHttpSession session = new MockHttpSession();
        carrinhoService.adicionarProduto(session, notebook, 1);

        // Clique no botão '+' (acao = incrementar)
        carrinhoController.atualizar(1, 1, "incrementar", session, new RedirectAttributesModelMap());
        assertEquals(2, carrinhoService.contarItens(session));

        // Clique novamente no botão '+' (acao = incrementar)
        carrinhoController.atualizar(1, 2, "incrementar", session, new RedirectAttributesModelMap());
        assertEquals(3, carrinhoService.contarItens(session));

        // Clique no botão '-' (acao = decrementar)
        carrinhoController.atualizar(1, 3, "decrementar", session, new RedirectAttributesModelMap());
        assertEquals(2, carrinhoService.contarItens(session));
    }

    @Test
    void deveFinalizarCompraGerandoPedidoELimpandoCarrinho() {
        MockHttpSession session = new MockHttpSession();
        carrinhoService.adicionarProduto(session, calculadora, 3);

        Aluno aluno = new Aluno();
        aluno.setIdAluno(10);
        aluno.setNomeAluno("Maria Silva");

        Pedido pedido = carrinhoService.finalizarCompra(session, aluno, LocalDate.of(2026, 11, 17));
        assertNotNull(pedido);
        assertEquals(100, pedido.getIdPedido());
        assertEquals(1, pedido.getItens().size());
        assertEquals(3, pedido.getItens().get(0).getQuantidade());
        assertEquals(0, carrinhoService.contarItens(session));
    }

    @Test
    void deveFiltrarEOrdenarProdutosComEncontrabilidade() {
        // Busca insensível a acentos e caixa ("cientifica" encontra "Científica")
        List<Produto> buscaTermo = produtoService.buscarComFiltros("cientifica", null, null, null, null);
        assertEquals(1, buscaTermo.size());
        assertEquals("Casio", buscaTermo.get(0).getMarcaProduto());

        // Filtro por faixa de preço e ordenação por menor preço
        List<Produto> buscaPreco = produtoService.buscarComFiltros(
                null, null, new BigDecimal("50.00"), new BigDecimal("300.00"), "menor_preco");
        assertEquals(2, buscaPreco.size());
        assertEquals("Calculadora Científica", buscaPreco.get(0).getDescricaoProduto());
        assertEquals("Mochila Universitária Impermeável", buscaPreco.get(1).getDescricaoProduto());

        // Listagem de marcas distintas ordenadas
        List<String> marcas = produtoService.listarMarcas();
        assertEquals(Arrays.asList("Casio", "Dell", "Samsonite"), marcas);
    }
}
