package com.novosiga.novosiga.controller;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.novosiga.novosiga.model.Aluno;
import com.novosiga.novosiga.model.Curso;
import com.novosiga.novosiga.model.Disciplina;
import com.novosiga.novosiga.model.Pedido;
import com.novosiga.novosiga.model.Produto;
import com.novosiga.novosiga.model.Professor;
import com.novosiga.novosiga.service.AlunoService;
import com.novosiga.novosiga.service.CursoService;
import com.novosiga.novosiga.service.DisciplinaService;
import com.novosiga.novosiga.service.PedidoService;
import com.novosiga.novosiga.service.ProdutoService;
import com.novosiga.novosiga.service.ProfessorService;

@Controller
@RequestMapping("/buscar")
public class BuscaController {

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private AlunoService alunoService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private ProfessorService professorService;

    @Autowired
    private DisciplinaService disciplinaService;

    @Autowired
    private PedidoService pedidoService;

    @GetMapping
    public String buscar(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "modulo", required = false, defaultValue = "todos") String modulo,
            Model model) {
        String termo = q != null ? q.trim() : "";
        String termoNorm = ProdutoService.normalizar(termo);

        List<Produto> produtos = Collections.emptyList();
        List<Aluno> alunos = Collections.emptyList();
        List<Curso> cursos = Collections.emptyList();
        List<Professor> professores = Collections.emptyList();
        List<Disciplina> disciplinas = Collections.emptyList();
        List<Pedido> pedidos = Collections.emptyList();

        boolean buscarTodos = "todos".equalsIgnoreCase(modulo) || modulo == null || modulo.isBlank();

        if (!termoNorm.isEmpty()) {
            if (buscarTodos || "produtos".equalsIgnoreCase(modulo)) {
                produtos = produtoService.buscarComFiltros(termo, null, null, null, null);
            }
            if (buscarTodos || "alunos".equalsIgnoreCase(modulo)) {
                alunos = alunoService.findAll().stream()
                        .filter(a -> contem(a.getNomeAluno(), termoNorm)
                                || contem(a.getCpfAluno(), termoNorm)
                                || contem(a.getCidadeAluno(), termoNorm)
                                || contem(a.getBairroAluno(), termoNorm)
                                || (a.getCurso() != null && contem(a.getCurso().getNomeCurso(), termoNorm))
                                || String.valueOf(a.getIdAluno()).equals(termoNorm))
                        .collect(Collectors.toList());
            }
            if (buscarTodos || "cursos".equalsIgnoreCase(modulo)) {
                cursos = cursoService.findAll().stream()
                        .filter(c -> contem(c.getNomeCurso(), termoNorm)
                                || contem(c.getDescricaoCurso(), termoNorm)
                                || String.valueOf(c.getIdCurso()).equals(termoNorm))
                        .collect(Collectors.toList());
            }
            if (buscarTodos || "professores".equalsIgnoreCase(modulo)) {
                professores = professorService.findAll().stream()
                        .filter(p -> contem(p.getNomeProfessor(), termoNorm)
                                || contem(p.getCpfProfessor(), termoNorm)
                                || contem(p.getGraduacaoProfessor(), termoNorm)
                                || contem(p.getEnderecoProfessor(), termoNorm)
                                || String.valueOf(p.getIdProfessor()).equals(termoNorm))
                        .collect(Collectors.toList());
            }
            if (buscarTodos || "disciplinas".equalsIgnoreCase(modulo)) {
                disciplinas = disciplinaService.findAll().stream()
                        .filter(d -> contem(d.getNomeDisciplina(), termoNorm)
                                || contem(d.getSiglaDisciplina(), termoNorm)
                                || (d.getCurso() != null && contem(d.getCurso().getNomeCurso(), termoNorm))
                                || (d.getProfessor() != null && contem(d.getProfessor().getNomeProfessor(), termoNorm))
                                || String.valueOf(d.getIdDisciplina()).equals(termoNorm))
                        .collect(Collectors.toList());
            }
            if (buscarTodos || "pedidos".equalsIgnoreCase(modulo)) {
                pedidos = pedidoService.findAll().stream()
                        .filter(ped -> String.valueOf(ped.getIdPedido()).equals(termoNorm)
                                || (ped.getAluno() != null && contem(ped.getAluno().getNomeAluno(), termoNorm))
                                || (ped.getDataPedido() != null && ped.getDataPedido().toString().contains(termoNorm)))
                        .collect(Collectors.toList());
            }
        }

        int totalResultados = produtos.size()
                + alunos.size()
                + cursos.size()
                + professores.size()
                + disciplinas.size()
                + pedidos.size();

        model.addAttribute("termoBusca", termo);
        model.addAttribute("moduloFiltro", modulo != null ? modulo : "todos");
        model.addAttribute("totalResultados", totalResultados);
        model.addAttribute("produtosEncontrados", produtos);
        model.addAttribute("alunosEncontrados", alunos);
        model.addAttribute("cursosEncontrados", cursos);
        model.addAttribute("professoresEncontrados", professores);
        model.addAttribute("disciplinasEncontradas", disciplinas);
        model.addAttribute("pedidosEncontrados", pedidos);
        return "busca/resultados";
    }

    private boolean contem(String valor, String termoNorm) {
        return ProdutoService.normalizar(valor).contains(termoNorm);
    }
}
