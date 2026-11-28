package com.novosiga.novosiga.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.model.Aluno;
import com.novosiga.novosiga.model.Curso;
import com.novosiga.novosiga.model.Disciplina;
import com.novosiga.novosiga.model.ItemDoPedido;
import com.novosiga.novosiga.model.Pedido;
import com.novosiga.novosiga.model.Produto;
import com.novosiga.novosiga.model.Professor;
import com.novosiga.novosiga.repository.AlunoRepository;
import com.novosiga.novosiga.repository.CursoRepository;
import com.novosiga.novosiga.repository.DisciplinaRepository;
import com.novosiga.novosiga.repository.PedidoRepository;
import com.novosiga.novosiga.repository.ProdutoRepository;
import com.novosiga.novosiga.repository.ProfessorRepository;
import com.novosiga.novosiga.service.PedidoService;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CursoRepository cursoRepository;
    private final ProfessorRepository professorRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AlunoRepository alunoRepository;
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoService pedidoService;

    public DataSeeder(
            CursoRepository cursoRepository,
            ProfessorRepository professorRepository,
            DisciplinaRepository disciplinaRepository,
            AlunoRepository alunoRepository,
            ProdutoRepository produtoRepository,
            PedidoRepository pedidoRepository,
            PedidoService pedidoService) {
        this.cursoRepository = cursoRepository;
        this.professorRepository = professorRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.alunoRepository = alunoRepository;
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
        this.pedidoService = pedidoService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        List<Curso> cursos = popularCursos();
        List<Professor> professores = popularProfessores();
        popularDisciplinas(cursos, professores);
        List<Aluno> alunos = popularAlunos(cursos);
        List<Produto> produtos = popularProdutos();
        popularPedidos(alunos, produtos);
    }

    private List<Curso> popularCursos() {
        Set<String> existentes = cursoRepository.findAll().stream()
                .map(Curso::getNomeCurso)
                .collect(Collectors.toSet());

        List<Curso> candidatos = List.of(
                new Curso(null, "Tecnologia em Sistemas para Internet",
                        "Formação voltada ao desenvolvimento de aplicações Web, arquitetura da informação e encontrabilidade.", 2400),
                new Curso(null, "Análise e Desenvolvimento de Sistemas",
                        "Projeto, implementação e manutenção de sistemas corporativos e bancos de dados.", 2100),
                new Curso(null, "Engenharia de Software",
                        "Processos ágeis, qualidade de software, testes automatizados e arquitetura distribuída.", 3600),
                new Curso(null, "Ciência de Dados e Inteligência Artificial",
                        "Modelagem estatística, aprendizado de máquina e visualização de grandes volumes de dados.", 2800));

        List<Curso> novos = candidatos.stream()
                .filter(c -> !existentes.contains(c.getNomeCurso()))
                .collect(Collectors.toList());
        if (!novos.isEmpty()) {
            cursoRepository.saveAll(novos);
        }
        return cursoRepository.findAll();
    }

    private List<Professor> popularProfessores() {
        Set<String> existentes = professorRepository.findAll().stream()
                .map(Professor::getCpfProfessor)
                .collect(Collectors.toSet());

        List<Professor> candidatos = List.of(
                new Professor(null, "Prof. Dr. Ricardo Mendes", "11122233344", "123456789", "14991112233",
                        "Av. Universitária, 450 - Centro", "Doutorado em Ciência da Computação"),
                new Professor(null, "Profa. Ma. Fernanda Oliveira", "22233344455", "234567890", "14992223344",
                        "Rua das Acácias, 128 - Jardim Paulista", "Mestrado em Engenharia de Software"),
                new Professor(null, "Prof. Me. Carlos Eduardo Lima", "33344455566", "345678901", "14993334455",
                        "Rua Quinze de Novembro, 890 - Centro", "Mestrado em Sistemas de Informação"),
                new Professor(null, "Profa. Dra. Juliana Costa", "44455566677", "456789012", "14994445566",
                        "Av. Paulista, 1020 - Vila Nova", "Doutorado em Arquitetura da Informação"));

        List<Professor> novos = candidatos.stream()
                .filter(p -> !existentes.contains(p.getCpfProfessor()))
                .collect(Collectors.toList());
        if (!novos.isEmpty()) {
            professorRepository.saveAll(novos);
        }
        return professorRepository.findAll();
    }

    private void popularDisciplinas(List<Curso> cursos, List<Professor> professores) {
        if (cursos.isEmpty() || professores.isEmpty()) {
            return;
        }
        Set<String> existentes = disciplinaRepository.findAll().stream()
                .map(Disciplina::getSiglaDisciplina)
                .collect(Collectors.toSet());

        Curso tsi = cursos.stream()
                .filter(c -> "Tecnologia em Sistemas para Internet".equals(c.getNomeCurso()))
                .findFirst().orElse(cursos.get(0));
        Curso ads = cursos.stream()
                .filter(c -> "Análise e Desenvolvimento de Sistemas".equals(c.getNomeCurso()))
                .findFirst().orElse(tsi);
        Curso esw = cursos.stream()
                .filter(c -> "Engenharia de Software".equals(c.getNomeCurso()))
                .findFirst().orElse(tsi);

        Professor p1 = professores.get(0);
        Professor p2 = professores.size() > 1 ? professores.get(1) : p1;
        Professor p3 = professores.size() > 2 ? professores.get(2) : p1;
        Professor p4 = professores.size() > 3 ? professores.get(3) : p1;

        List<Disciplina> candidatos = List.of(
                new Disciplina(null, "Projeto de Encontrabilidade", "ENC01", 80, p4, tsi),
                new Disciplina(null, "Desenvolvimento Web Back-end", "WEB02", 80, p1, tsi),
                new Disciplina(null, "Banco de Dados Relacional", "BDR01", 80, p3, ads),
                new Disciplina(null, "Interface Humano-Computador", "IHC01", 60, p4, tsi),
                new Disciplina(null, "Estrutura de Dados e Algoritmos", "EDA01", 80, p1, ads),
                new Disciplina(null, "Engenharia de Requisitos", "ERE01", 60, p2, esw));

        List<Disciplina> novas = candidatos.stream()
                .filter(d -> !existentes.contains(d.getSiglaDisciplina()))
                .collect(Collectors.toList());
        if (!novas.isEmpty()) {
            disciplinaRepository.saveAll(novas);
        }
    }

    private List<Aluno> popularAlunos(List<Curso> cursos) {
        Set<String> existentes = alunoRepository.findAll().stream()
                .map(Aluno::getCpfAluno)
                .collect(Collectors.toSet());

        Curso tsi = cursos.stream()
                .filter(c -> "Tecnologia em Sistemas para Internet".equals(c.getNomeCurso()))
                .findFirst().orElse(!cursos.isEmpty() ? cursos.get(0) : null);
        Curso ads = cursos.stream()
                .filter(c -> "Análise e Desenvolvimento de Sistemas".equals(c.getNomeCurso()))
                .findFirst().orElse(tsi);
        Curso esw = cursos.stream()
                .filter(c -> "Engenharia de Software".equals(c.getNomeCurso()))
                .findFirst().orElse(tsi);

        List<Aluno> candidatos = List.of(
                new Aluno(null, "Gabriel Aguera Baria", "Centro", "Bauru", "SP", "17010001",
                        "14998112233", "50123456789", null, null, tsi),
                new Aluno(null, "João Vitor Carvalho", "Jardim Estoril", "Bauru", "SP", "17016100",
                        "14998223344", "50234567890", null, null, tsi),
                new Aluno(null, "Murilo Brandini Zague", "Vila Universitária", "Bauru", "SP", "17012200",
                        "14998334455", "50345678901", null, null, tsi),
                new Aluno(null, "Ana Carolina Souza", "Higienópolis", "Marília", "SP", "17500020",
                        "14998445566", "50456789012", null, null, ads),
                new Aluno(null, "Lucas Henrique Ferreira", "Centro", "Jaú", "SP", "17201010",
                        "14998556677", "50567890123", null, null, esw),
                new Aluno(null, "Beatriz Almeida Santos", "Altos da Cidade", "Bauru", "SP", "17014030",
                        "14998667788", "50678901234", null, null, ads));

        List<Aluno> novos = candidatos.stream()
                .filter(a -> !existentes.contains(a.getCpfAluno()))
                .collect(Collectors.toList());
        if (!novos.isEmpty()) {
            alunoRepository.saveAll(novos);
        }
        return alunoRepository.findAll();
    }

    private List<Produto> popularProdutos() {
        Set<String> existentes = produtoRepository.findAll().stream()
                .map(Produto::getDescricaoProduto)
                .collect(Collectors.toSet());

        List<Produto> candidatos = List.of(
                new Produto(null, "Notebook Acadêmico 15\" SSD 512GB", "Dell", "Inspiron 15",
                        new BigDecimal("3599.00"), null, null, null),
                new Produto(null, "Monitor LED 24\" Full HD IPS", "Dell", "P2422H",
                        new BigDecimal("1190.00"), null, null, null),
                new Produto(null, "Calculadora Científica 240 Funções", "Casio", "FX-82MS",
                        new BigDecimal("89.90"), null, null, null),
                new Produto(null, "Calculadora Gráfica Programável", "Casio", "FX-9860GIII",
                        new BigDecimal("499.00"), null, null, null),
                new Produto(null, "Mouse Sem Fio Ergonômico", "Logitech", "M280",
                        new BigDecimal("94.50"), null, null, null),
                new Produto(null, "Teclado Mecânico Compacto TKL", "Logitech", "K835",
                        new BigDecimal("349.90"), null, null, null),
                new Produto(null, "Headset USB com Microfone Noise Cancelling", "Logitech", "H390",
                        new BigDecimal("189.00"), null, null, null),
                new Produto(null, "Mochila Universitária Impermeável para Notebook", "Samsonite", "Campus Pro",
                        new BigDecimal("279.90"), null, null, null),
                new Produto(null, "Caderno Universitário 10 Matérias Capa Dura", "Tilibra", "Académie",
                        new BigDecimal("34.90"), null, null, null),
                new Produto(null, "Caderno Inteligente Reposicionável", "Tilibra", "Connect",
                        new BigDecimal("58.50"), null, null, null),
                new Produto(null, "Kit Canetas Marca-Texto Pastel (6 cores)", "Faber-Castell", "Grifpen",
                        new BigDecimal("24.90"), null, null, null),
                new Produto(null, "Fone de Ouvido Bluetooth On-Ear", "JBL", "Tune 520BT",
                        new BigDecimal("229.00"), null, null, null));

        List<Produto> novos = candidatos.stream()
                .filter(p -> !existentes.contains(p.getDescricaoProduto()))
                .collect(Collectors.toList());
        if (!novos.isEmpty()) {
            produtoRepository.saveAll(novos);
        }
        return produtoRepository.findAll();
    }

    private void popularPedidos(List<Aluno> alunos, List<Produto> produtos) {
        if (pedidoRepository.count() >= 5 || alunos.size() < 3 || produtos.size() < 10) {
            return;
        }
        Aluno a1 = alunos.stream().filter(a -> "50123456789".equals(a.getCpfAluno())).findFirst().orElse(alunos.get(0));
        Aluno a2 = alunos.stream().filter(a -> "50234567890".equals(a.getCpfAluno())).findFirst().orElse(alunos.get(1));
        Aluno a3 = alunos.stream().filter(a -> "50345678901".equals(a.getCpfAluno())).findFirst().orElse(alunos.get(2));

        Produto calc = produtos.stream().filter(p -> p.getDescricaoProduto().contains("Calculadora Científica")).findFirst().orElse(produtos.get(0));
        Produto caderno = produtos.stream().filter(p -> p.getDescricaoProduto().contains("Caderno Universitário")).findFirst().orElse(produtos.get(1));
        Produto canetas = produtos.stream().filter(p -> p.getDescricaoProduto().contains("Canetas Marca-Texto")).findFirst().orElse(produtos.get(2));
        Produto mouse = produtos.stream().filter(p -> p.getDescricaoProduto().contains("Mouse Sem Fio")).findFirst().orElse(produtos.get(3));
        Produto teclado = produtos.stream().filter(p -> p.getDescricaoProduto().contains("Teclado Mecânico")).findFirst().orElse(produtos.get(4));
        Produto mochila = produtos.stream().filter(p -> p.getDescricaoProduto().contains("Mochila Universitária")).findFirst().orElse(produtos.get(5));
        Produto fone = produtos.stream().filter(p -> p.getDescricaoProduto().contains("Fone de Ouvido")).findFirst().orElse(produtos.get(6));

        criarPedido(a1, LocalDate.now().minusDays(4), List.of(
                novoItem(calc, 1),
                novoItem(caderno, 2),
                novoItem(canetas, 1)));

        criarPedido(a2, LocalDate.now().minusDays(2), List.of(
                novoItem(mouse, 1),
                novoItem(teclado, 1)));

        criarPedido(a3, LocalDate.now().minusDays(1), List.of(
                novoItem(mochila, 1),
                novoItem(fone, 1)));
    }

    private ItemDoPedido novoItem(Produto produto, int quantidade) {
        ItemDoPedido item = new ItemDoPedido();
        item.setProduto(produto);
        item.setQuantidade(quantidade);
        return item;
    }

    private void criarPedido(Aluno aluno, LocalDate data, List<ItemDoPedido> itens) {
        Pedido pedido = new Pedido();
        pedido.setAluno(aluno);
        pedido.setDataPedido(data);
        pedido.setItens(new ArrayList<>(itens));
        pedidoService.save(pedido);
    }
}
