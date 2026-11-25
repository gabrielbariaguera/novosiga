package com.novosiga.novosiga.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.novosiga.novosiga.model.Aluno;
import com.novosiga.novosiga.repository.AlunoRepository;

@Service
public class AlunoService {
    @Autowired
    private AlunoRepository alunoRepository;

    //Método para salvar um aluno
    public Aluno save(Aluno aluno){
        return alunoRepository.save(aluno);
    }

    //Método para listar todos os alunos
    public List<Aluno> findAll(){
        return alunoRepository.findAll();
    }

    //Método para excluir um aluno
    public void deleteById(Integer id){
        alunoRepository.deleteById(id);
    }

    //Método para buscar alun pelo id
    public Aluno findById(Integer id){
        return alunoRepository.findById(id).orElse(null);
    }
}
