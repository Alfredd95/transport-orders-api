package com.example.demo.service;

import com.example.demo.dto.Alumno;
import com.example.demo.repository.AlumnoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlumnoService {

    @Autowired
    private AlumnoRepository repository;

    public List<Alumno> listarTodos() { return repository.findAll(); }

    public Alumno buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Alumno no encontrado"));
    }

    public Alumno guardar(Alumno alumno) { return repository.save(alumno); }

    public void eliminar(Long id) { repository.deleteById(id); }

}
