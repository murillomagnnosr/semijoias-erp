package com.semijoiaserp.dashboard;

import com.semijoiaserp.entity.Categoria;
import com.semijoiaserp.entity.LancamentoFinanceiro;
import com.semijoiaserp.entity.Produto;
import com.semijoiaserp.entity.Venda;
import com.semijoiaserp.repository.CategoriaRepository;
import com.semijoiaserp.repository.ClienteRepository;
import com.semijoiaserp.repository.LancamentoFinanceiroRepository;
import com.semijoiaserp.repository.ProdutoRepository;
import com.semijoiaserp.repository.SystemConfigurationRepository;
import com.semijoiaserp.repository.VendaItemRepository;
import com.semijoiaserp.repository.VendaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Transactional(readOnly = true)
public class DashboardService {

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private SystemConfigurationRepository configRepository;

    @Autowired
    private LancamentoFinanceiroRepository lancamentoRepository;

    @Autowired
    private VendaItemRepository vendaItemRepository;

    public Map<String, Object> obterIndicadores() {
        Map<String, Object> dados = new HashMap<>();

        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime inicioDia = agora.toLocalDate().atStartOfDay();
        LocalDateTime inicioMes = agora.toLocalDate().withDayOfMonth(1).atStartOfDay();

        BigDecimal faturamentoDia = nz(vendaRepository.totalVendasPeriodo(inicioDia, agora));
        BigDecimal faturamentoMes = nz(vendaRepository.totalVendasPeriodo(inicioMes, agora));

        long estoqueMinimo = obterEstoqueMinimo();

        dados.put("faturamentoDia", faturamentoDia);
        dados.put("faturamentoMes", faturamentoMes);
        dados.put("totalProdutos", produtoRepository.count());
        dados.put("produtosSemEstoque", produtoRepository.countProdutosSemEstoque());
        dados.put("estoqueBaixo", (long) produtoRepository
            .findProdutosEstoqueBaixo(estoqueMinimo, Produto.StatusProduto.ATIVO).size());
        dados.put("totalClientes", clienteRepository.count());
        dados.put("totalVendas", vendaRepository.count());
        dados.put("totalCategorias", categoriaRepository.count());

        // Dados para o gráfico: produtos por categoria
        List<String> categoriaLabels = new ArrayList<>();
        List<Long> categoriaValores = new ArrayList<>();
        for (Categoria categoria : categoriaRepository.findByAtivoTrue()) {
            categoriaLabels.add(categoria.getNome());
            categoriaValores.add(produtoRepository
                .countByCategoriaIdAndStatus(categoria.getId(), Produto.StatusProduto.ATIVO));
        }
        dados.put("categoriaLabels", categoriaLabels);
        dados.put("categoriaValores", categoriaValores);

        // ---- Indicadores financeiros (RF19) ----
        LocalDate inicioMesData = agora.toLocalDate().with(TemporalAdjusters.firstDayOfMonth());
        LocalDate fimMesData = agora.toLocalDate().with(TemporalAdjusters.lastDayOfMonth());

        BigDecimal receitas = lancamentoRepository.somaPorTipoEPeriodo(
            LancamentoFinanceiro.TipoLancamento.ENTRADA, inicioMesData, fimMesData);
        BigDecimal despesas = lancamentoRepository.somaPorTipoEPeriodo(
            LancamentoFinanceiro.TipoLancamento.SAIDA, inicioMesData, fimMesData);
        BigDecimal cmv = vendaItemRepository.custoMercadoriaVendida(
            Venda.StatusVenda.CONFIRMADA, inicioMes, agora);
        // Lucro Bruto = Faturamento de vendas − Custo da Mercadoria Vendida (CMV)
        BigDecimal lucroBruto = faturamentoMes.subtract(cmv);
        // Lucro Líquido = Lucro Bruto − Despesas operacionais (sempre <= lucro bruto)
        BigDecimal lucroLiquido = lucroBruto.subtract(despesas);
        BigDecimal saldoAtual = lancamentoRepository.saldoAtual();

        long vendasMes = vendaRepository.countVendasPeriodo(inicioMes, agora);
        BigDecimal ticketMedio = vendasMes > 0
            ? faturamentoMes.divide(BigDecimal.valueOf(vendasMes), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        dados.put("receitas", receitas);
        dados.put("despesas", despesas);
        dados.put("lucroBruto", lucroBruto);
        dados.put("lucroLiquido", lucroLiquido);
        dados.put("saldoAtual", saldoAtual);
        dados.put("ticketMedio", ticketMedio);

        // ---- Produtos e categorias mais vendidos (RF19) ----
        List<String> maisVendidosLabels = new ArrayList<>();
        List<Long> maisVendidosValores = new ArrayList<>();
        for (Object[] linha : vendaItemRepository.produtosMaisVendidos(Venda.StatusVenda.CONFIRMADA, PageRequest.of(0, 5))) {
            maisVendidosLabels.add((String) linha[0]);
            maisVendidosValores.add(((Number) linha[1]).longValue());
        }
        dados.put("maisVendidosLabels", maisVendidosLabels);
        dados.put("maisVendidosValores", maisVendidosValores);

        List<String> catVendidasLabels = new ArrayList<>();
        List<Long> catVendidasValores = new ArrayList<>();
        for (Object[] linha : vendaItemRepository.categoriasMaisVendidas(Venda.StatusVenda.CONFIRMADA, PageRequest.of(0, 5))) {
            catVendidasLabels.add((String) linha[0]);
            catVendidasValores.add(((Number) linha[1]).longValue());
        }
        dados.put("catVendidasLabels", catVendidasLabels);
        dados.put("catVendidasValores", catVendidasValores);

        return dados;
    }

    private long obterEstoqueMinimo() {
        return configRepository.findByChave("estoque.minimo")
            .map(c -> {
                try {
                    return Long.parseLong(c.getValor());
                } catch (NumberFormatException e) {
                    return 10L;
                }
            })
            .orElse(10L);
    }

    private BigDecimal nz(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
