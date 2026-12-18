package com.dudazfd.cotacoes.controller;

import com.dudazfd.cotacoes.domain.StatusCotacao;
import com.dudazfd.cotacoes.dto.CotacaoDtos.CotacaoRequest;
import com.dudazfd.cotacoes.dto.CotacaoDtos.CotacaoResponse;
import com.dudazfd.cotacoes.dto.CotacaoDtos.StatusRequest;
import com.dudazfd.cotacoes.service.CotacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/cotacoes")
@Tag(name = "Cotações", description = "Criação, cálculo e ciclo de vida das cotações")
public class CotacaoController {

    private final CotacaoService service;

    public CotacaoController(CotacaoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista cotações, com filtro opcional por status")
    public List<CotacaoResponse> listar(@RequestParam(required = false) StatusCotacao status) {
        return service.listar(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha uma cotação com itens, preços de venda e resumo financeiro")
    public CotacaoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @Operation(summary = "Cria uma cotação em RASCUNHO e calcula os totais")
    public ResponseEntity<CotacaoResponse> criar(@Valid @RequestBody CotacaoRequest req) {
        CotacaoResponse criada = service.criar(req);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri()).body(criada);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Muda o status (RASCUNHO → ENVIADA → APROVADA/RECUSADA, ou CANCELADA)")
    public CotacaoResponse mudarStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        return service.mudarStatus(id, req.status());
    }
}
