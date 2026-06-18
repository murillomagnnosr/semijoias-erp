package com.semijoiaserp.service;

import com.semijoiaserp.dto.request.LancamentoRequestDTO;
import com.semijoiaserp.dto.response.FluxoCaixaDTO;
import com.semijoiaserp.dto.response.LancamentoResponseDTO;
import com.semijoiaserp.entity.LancamentoFinanceiro;
import com.semijoiaserp.entity.Venda;
import com.semijoiaserp.repository.LancamentoFinanceiroRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Slf4j
@Service
@Transactional
public class LancamentoFinanceiroService {

    @Autowired
    private LancamentoFinanceiroRepository repository;

    public LancamentoResponseDTO criar(LancamentoRequestDTO dto) {
        LancamentoFinanceiro l = LancamentoFinanceiro.builder()
            .tipo(LancamentoFinanceiro.TipoLancamento.valueOf(dto.getTipo().toUpperCase()))
            .categoria(LancamentoFinanceiro.CategoriaLancamento.valueOf(dto.getCategoria().toUpperCase()))
            .descricao(dto.getDescricao())
            .valor(dto.getValor())
            .data(dto.getData() != null ? dto.getData() : LocalDate.now())
            .origem("Manual")
            .build();
        l = repository.save(l);
        return toResponse(l);
    }

    public List<LancamentoResponseDTO> listar(LocalDate inicio, LocalDate fim) {
        return repository.findByDataBetweenOrderByDataDesc(inicio, fim)
            .stream().map(this::toResponse).toList();
    }

    public FluxoCaixaDTO fluxoCaixa(String periodo, LocalDate referencia) {
        LocalDate ref = referencia != null ? referencia : LocalDate.now();
        LocalDate inicio;
        LocalDate fim;

        switch (periodo == null ? "MES" : periodo.toUpperCase()) {
            case "DIA" -> { inicio = ref; fim = ref; }
            case "SEMANA" -> {
                inicio = ref.with(DayOfWeek.MONDAY);
                fim = ref.with(DayOfWeek.SUNDAY);
            }
            case "ANO" -> {
                inicio = ref.with(TemporalAdjusters.firstDayOfYear());
                fim = ref.with(TemporalAdjusters.lastDayOfYear());
            }
            default -> {
                inicio = ref.with(TemporalAdjusters.firstDayOfMonth());
                fim = ref.with(TemporalAdjusters.lastDayOfMonth());
            }
        }

        BigDecimal saldoInicial = repository.saldoAntesDe(inicio);
        BigDecimal entradas = repository.somaPorTipoEPeriodo(LancamentoFinanceiro.TipoLancamento.ENTRADA, inicio, fim);
        BigDecimal saidas = repository.somaPorTipoEPeriodo(LancamentoFinanceiro.TipoLancamento.SAIDA, inicio, fim);
        BigDecimal saldoFinal = saldoInicial.add(entradas).subtract(saidas);

        return FluxoCaixaDTO.builder()
            .periodo(periodo == null ? "MES" : periodo.toUpperCase())
            .dataInicio(inicio)
            .dataFim(fim)
            .saldoInicial(saldoInicial)
            .entradas(entradas)
            .saidas(saidas)
            .saldoFinal(saldoFinal)
            .build();
    }

    // ---- Integrações internas ----

    public void registrarVenda(Venda venda) {
        LancamentoFinanceiro l = LancamentoFinanceiro.builder()
            .tipo(LancamentoFinanceiro.TipoLancamento.ENTRADA)
            .categoria(LancamentoFinanceiro.CategoriaLancamento.VENDA)
            .descricao("Venda #" + venda.getId())
            .valor(venda.getValorTotal())
            .data(venda.getDataVenda().toLocalDate())
            .origem("Venda")
            .vendaId(venda.getId())
            .build();
        repository.save(l);
    }

    public void estornarVenda(Long vendaId) {
        repository.deleteByVendaId(vendaId);
    }

    public void registrarSaida(LancamentoFinanceiro.CategoriaLancamento categoria, String descricao,
                              BigDecimal valor, LocalDate data, Long contaPagarId) {
        LancamentoFinanceiro l = LancamentoFinanceiro.builder()
            .tipo(LancamentoFinanceiro.TipoLancamento.SAIDA)
            .categoria(categoria)
            .descricao(descricao)
            .valor(valor)
            .data(data != null ? data : LocalDate.now())
            .origem("Conta a Pagar")
            .contaPagarId(contaPagarId)
            .build();
        repository.save(l);
    }

    public void registrarRecebimento(String descricao, BigDecimal valor, LocalDate data, Long contaReceberId) {
        LancamentoFinanceiro l = LancamentoFinanceiro.builder()
            .tipo(LancamentoFinanceiro.TipoLancamento.ENTRADA)
            .categoria(LancamentoFinanceiro.CategoriaLancamento.RECEBIMENTO)
            .descricao(descricao)
            .valor(valor)
            .data(data != null ? data : LocalDate.now())
            .origem("Conta a Receber")
            .contaReceberId(contaReceberId)
            .build();
        repository.save(l);
    }

    private LancamentoResponseDTO toResponse(LancamentoFinanceiro l) {
        return LancamentoResponseDTO.builder()
            .id(l.getId())
            .tipo(l.getTipo().name())
            .categoria(l.getCategoria().name())
            .descricao(l.getDescricao())
            .valor(l.getValor())
            .data(l.getData())
            .origem(l.getOrigem())
            .vendaId(l.getVendaId())
            .build();
    }
}
