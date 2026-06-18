package com.semijoiaserp.exportacao;

import com.semijoiaserp.entity.*;
import com.semijoiaserp.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
public class ExportacaoService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private FornecedorRepository fornecedorRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private VendaRepository vendaRepository;
    @Autowired private MovimentacaoEstoqueRepository movimentacaoRepository;
    @Autowired private ContaPagarRepository contaPagarRepository;
    @Autowired private ContaReceberRepository contaReceberRepository;
    @Autowired private InventarioRepository inventarioRepository;
    @Autowired private LancamentoFinanceiroRepository lancamentoRepository;
    @Autowired private SystemConfigurationRepository configRepository;

    public byte[] exportar(String entidade) {
        return switch (entidade.toLowerCase()) {
            case "produtos" -> produtos();
            case "categorias" -> categorias();
            case "clientes" -> clientes();
            case "fornecedores" -> fornecedores();
            case "usuarios" -> usuarios();
            case "vendas" -> vendas();
            case "movimentacoes" -> movimentacoes();
            case "contas-pagar" -> contasPagar();
            case "contas-receber" -> contasReceber();
            case "inventarios" -> inventarios();
            case "lancamentos" -> lancamentos();
            case "configuracoes" -> configuracoes();
            default -> throw new IllegalArgumentException("Entidade não suportada: " + entidade);
        };
    }

    private byte[] produtos() {
        List<String> h = Arrays.asList("ID", "Código", "Nome", "Categoria", "Preço Compra", "Preço Venda",
            "Custo Total", "Estoque", "Estoque Mínimo", "Status");
        return gerar("Produtos", h, produtoRepository.findAll().stream().map(p -> Arrays.<Object>asList(
            p.getId(), p.getCodigo(), p.getNome(),
            p.getCategoria() != null ? p.getCategoria().getNome() : "",
            p.getPrecoCompra(), p.getPrecoVenda(), p.getCustoTotal(),
            p.getQuantidadeEstoque(), p.getEstoqueMinimo(), p.getStatus().name())).toList());
    }

    private byte[] categorias() {
        List<String> h = Arrays.asList("ID", "Nome", "Descrição", "Estoque Mínimo", "Ativo");
        return gerar("Categorias", h, categoriaRepository.findAll().stream().map(c -> Arrays.<Object>asList(
            c.getId(), c.getNome(), c.getDescricao(), c.getEstoqueMinimo(), c.getAtivo())).toList());
    }

    private byte[] clientes() {
        List<String> h = Arrays.asList("ID", "Nome", "CPF", "Telefone", "WhatsApp", "Instagram", "E-mail",
            "Endereço", "Cidade", "Estado", "CEP", "Ativo");
        return gerar("Clientes", h, clienteRepository.findAll().stream().map(c -> Arrays.<Object>asList(
            c.getId(), c.getNome(), c.getCpf(), c.getTelefone(), c.getWhatsapp(), c.getInstagram(),
            c.getEmail(), c.getEndereco(), c.getCidade(), c.getEstado(), c.getCep(), c.getAtivo())).toList());
    }

    private byte[] fornecedores() {
        List<String> h = Arrays.asList("ID", "Nome", "CNPJ", "Telefone", "E-mail", "Cidade", "Estado", "Ativo");
        return gerar("Fornecedores", h, fornecedorRepository.findAll().stream().map(f -> Arrays.<Object>asList(
            f.getId(), f.getNome(), f.getCnpj(), f.getTelefone(), f.getEmail(),
            f.getCidade(), f.getEstado(), f.getAtivo())).toList());
    }

    private byte[] usuarios() {
        List<String> h = Arrays.asList("ID", "Login", "Nome", "E-mail", "Perfil", "Ativo", "Último Acesso");
        return gerar("Usuarios", h, usuarioRepository.findAll().stream().map(u -> Arrays.<Object>asList(
            u.getId(), u.getLogin(), u.getNome(), u.getEmail(), u.getPerfil().name(), u.getAtivo(),
            u.getUltimoAcesso() != null ? u.getUltimoAcesso().format(DT) : "")).toList());
    }

    private byte[] vendas() {
        List<String> h = Arrays.asList("ID", "Data", "Cliente", "Forma Pagamento", "Total", "Status");
        return gerar("Vendas", h, vendaRepository.findAll().stream().map(v -> Arrays.<Object>asList(
            v.getId(), v.getDataVenda() != null ? v.getDataVenda().format(DT) : "",
            v.getCliente() != null ? v.getCliente().getNome() : "Consumidor não identificado",
            v.getFormaPagamento(), v.getValorTotal(), v.getStatus().name())).toList());
    }

    private byte[] movimentacoes() {
        List<String> h = Arrays.asList("ID", "Data", "Produto", "Tipo", "Quantidade", "Anterior", "Novo", "Motivo");
        return gerar("Movimentacoes", h, movimentacaoRepository.findAll().stream().map(m -> Arrays.<Object>asList(
            m.getId(), m.getDataMovimentacao() != null ? m.getDataMovimentacao().format(DT) : "",
            m.getProduto().getNome(), m.getTipo().name(), m.getQuantidade(),
            m.getQuantidadeAnterior(), m.getQuantidadeNova(), m.getMotivo())).toList());
    }

    private byte[] contasPagar() {
        List<String> h = Arrays.asList("ID", "Descrição", "Fornecedor", "Valor", "Vencimento", "Pagamento", "Status");
        return gerar("ContasPagar", h, contaPagarRepository.findAll().stream().map(c -> Arrays.<Object>asList(
            c.getId(), c.getDescricao(), c.getFornecedor() != null ? c.getFornecedor().getNome() : "",
            c.getValor(), c.getVencimento() != null ? c.getVencimento().format(D) : "",
            c.getDataPagamento() != null ? c.getDataPagamento().format(D) : "", c.getStatus().name())).toList());
    }

    private byte[] contasReceber() {
        List<String> h = Arrays.asList("ID", "Descrição", "Cliente", "Valor", "Vencimento", "Recebimento", "Status");
        return gerar("ContasReceber", h, contaReceberRepository.findAll().stream().map(c -> Arrays.<Object>asList(
            c.getId(), c.getDescricao(), c.getCliente() != null ? c.getCliente().getNome() : "",
            c.getValor(), c.getVencimento() != null ? c.getVencimento().format(D) : "",
            c.getDataRecebimento() != null ? c.getDataRecebimento().format(D) : "", c.getStatus().name())).toList());
    }

    private byte[] inventarios() {
        List<String> h = Arrays.asList("ID", "Descrição", "Status", "Criado em", "Concluído em");
        return gerar("Inventarios", h, inventarioRepository.findAll().stream().map(i -> Arrays.<Object>asList(
            i.getId(), i.getDescricao(), i.getStatus().name(),
            i.getDataCriacao() != null ? i.getDataCriacao().format(DT) : "",
            i.getDataConclusao() != null ? i.getDataConclusao().format(DT) : "")).toList());
    }

    private byte[] lancamentos() {
        List<String> h = Arrays.asList("ID", "Data", "Tipo", "Categoria", "Descrição", "Valor", "Origem");
        return gerar("Lancamentos", h, lancamentoRepository.findAll().stream().map(l -> Arrays.<Object>asList(
            l.getId(), l.getData() != null ? l.getData().format(D) : "", l.getTipo().name(),
            l.getCategoria().name(), l.getDescricao(), l.getValor(), l.getOrigem())).toList());
    }

    private byte[] configuracoes() {
        List<String> h = Arrays.asList("ID", "Chave", "Valor", "Descrição", "Editável");
        return gerar("Configuracoes", h, configRepository.findAll().stream().map(c -> Arrays.<Object>asList(
            c.getId(), c.getChave(), c.getValor(), c.getDescricao(), c.getEditavel())).toList());
    }

    /**
     * Gera uma planilha Excel (.xlsx) a partir de cabeçalhos e linhas.
     */
    public byte[] gerar(String nomeAba, List<String> headers, List<List<Object>> linhas) {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet(nomeAba);

            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }

            int r = 1;
            for (List<Object> linha : linhas) {
                Row row = sheet.createRow(r++);
                for (int c = 0; c < linha.size(); c++) {
                    Cell cell = row.createCell(c);
                    Object val = linha.get(c);
                    if (val == null) {
                        cell.setBlank();
                    } else if (val instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                    } else if (val instanceof Boolean b) {
                        cell.setCellValue(b ? "Sim" : "Não");
                    } else {
                        cell.setCellValue(val.toString());
                    }
                }
            }

            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Erro ao gerar Excel", e);
            throw new RuntimeException("Erro ao gerar Excel: " + e.getMessage(), e);
        }
    }
}
