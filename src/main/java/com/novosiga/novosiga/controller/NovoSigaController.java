package com.novosiga.novosiga.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.novosiga.novosiga.service.AlunoService;
import com.novosiga.novosiga.service.CursoService;
import com.novosiga.novosiga.service.DisciplinaService;
import com.novosiga.novosiga.service.PedidoService;
import com.novosiga.novosiga.service.ProdutoService;
import com.novosiga.novosiga.service.ProfessorService;

@Controller
public class NovoSigaController {

    @Autowired
    private AlunoService alunoService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private ProfessorService professorService;

    @Autowired
    private DisciplinaService disciplinaService;

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private PedidoService pedidoService;

    @GetMapping({"/", "/novosiga"})
    public String index(Model model) {
        model.addAttribute("totalAlunos", alunoService.findAll().size());
        model.addAttribute("totalCursos", cursoService.findAll().size());
        model.addAttribute("totalProfessores", professorService.findAll().size());
        model.addAttribute("totalDisciplinas", disciplinaService.findAll().size());
        model.addAttribute("totalProdutos", produtoService.findAll().size());
        model.addAttribute("totalPedidos", pedidoService.findAll().size());
        return "index";
    }
}
