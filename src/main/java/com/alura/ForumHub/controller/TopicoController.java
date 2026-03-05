package com.alura.ForumHub.controller;

import com.alura.ForumHub.domain.curso.Curso;
import com.alura.ForumHub.domain.curso.CursoRepository;
import com.alura.ForumHub.domain.topico.*;
import com.alura.ForumHub.domain.usuario.UsuarioRepository;
import com.alura.ForumHub.infra.ValidacaoException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @PostMapping
    @Transactional
    public ResponseEntity<DadosDetalhamentoTopico> cadastrar(@RequestBody @Valid DadosCadastroTopico dados,
            UriComponentsBuilder uriBuilder) {
        if (topicoRepository.existsByTituloAndMensagem(dados.titulo(), dados.mensagem())) {
            throw new ValidacaoException("Já existe um tópico com este título e mensagem!");
        }

        var autor = usuarioRepository.findByEmail(dados.nomeAutor());
        if (autor == null) {
            throw new ValidacaoException("Autor não encontrado!");
        }

        var curso = cursoRepository.findByNome(dados.nomeCurso())
                .orElseThrow(() -> new ValidacaoException("Curso não encontrado!"));

        var topico = new Topico(dados.titulo(), dados.mensagem(),
                (com.alura.ForumHub.domain.usuario.Usuario) autor, curso);
        topicoRepository.save(topico);

        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
        return ResponseEntity.created(uri).body(new DadosDetalhamentoTopico(topico));
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemTopico>> listar(
            @PageableDefault(size = 10, sort = { "dataCriacao" }) Pageable paginacao) {
        var page = topicoRepository.findAll(paginacao).map(DadosListagemTopico::new);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoTopico> detalhar(@PathVariable Long id) {
        var topico = topicoRepository.findById(id)
                .orElseThrow(EntityNotFoundException::new);
        return ResponseEntity.ok(new DadosDetalhamentoTopico(topico));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<DadosDetalhamentoTopico> atualizar(@PathVariable Long id,
            @RequestBody @Valid DadosAtualizacaoTopico dados) {
        var topico = topicoRepository.findById(id)
                .orElseThrow(EntityNotFoundException::new);

        Curso curso = null;
        if (dados.nomeCurso() != null) {
            curso = cursoRepository.findByNome(dados.nomeCurso())
                    .orElseThrow(() -> new ValidacaoException("Curso não encontrado!"));
        }

        topico.atualizar(dados, curso);
        return ResponseEntity.ok(new DadosDetalhamentoTopico(topico));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!topicoRepository.existsById(id)) {
            throw new EntityNotFoundException();
        }
        topicoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
