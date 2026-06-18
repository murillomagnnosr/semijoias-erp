package com.semijoiaserp.importacao;

import com.semijoiaserp.dto.response.ResultadoImportacaoDTO;
import com.semijoiaserp.entity.Categoria;
import com.semijoiaserp.entity.Cliente;
import com.semijoiaserp.entity.Produto;
import com.semijoiaserp.repository.CategoriaRepository;
import com.semijoiaserp.repository.ClienteRepository;
import com.semijoiaserp.repository.ProdutoRepository;
import com.semijoiaserp.service.EstoqueService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
public class ImportacaoService {

    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private EstoqueService estoqueService;

    public ResultadoImportacaoDTO importar(MultipartFile arquivo, String entidade) {
        ResultadoImportacaoDTO resultado = ResultadoImportacaoDTO.builder()
            .entidade(entidade).erros(new ArrayList<>()).build();

        List<List<String>> linhas;
        try {
            linhas = lerArquivo(arquivo);
        } catch (Exception e) {
            resultado.getErros().add("Erro ao ler o arquivo: " + e.getMessage());
            return resultado;
        }

        if (linhas.size() <= 1) {
            resultado.getErros().add("Arquivo vazio ou contém apenas o cabeçalho.");
            return resultado;
        }

        // Remove cabeçalho
        List<List<String>> dados = linhas.subList(1, linhas.size());
        resultado.setTotalLinhas(dados.size());

        switch (entidade.toLowerCase()) {
            case "categorias" -> importarCategorias(dados, resultado);
            case "clientes" -> importarClientes(dados, resultado);
            case "produtos" -> importarProdutos(dados, resultado);
            case "estoque" -> importarEstoque(dados, resultado);
            default -> resultado.getErros().add("Entidade não suportada: " + entidade);
        }

        resultado.setComErro(resultado.getErros().size());
        return resultado;
    }

    // ---- Categorias: nome, descricao ----
    private void importarCategorias(List<List<String>> dados, ResultadoImportacaoDTO r) {
        int linha = 1;
        for (List<String> col : dados) {
            linha++;
            try {
                String nome = get(col, 0);
                if (nome.isBlank()) { erro(r, linha, "nome é obrigatório"); continue; }
                if (categoriaRepository.existsByNome(nome)) { erro(r, linha, "categoria já existe: " + nome); continue; }
                categoriaRepository.save(Categoria.builder().nome(nome).descricao(get(col, 1)).ativo(true).build());
                r.setImportados(r.getImportados() + 1);
            } catch (Exception e) { erro(r, linha, e.getMessage()); }
        }
    }

    // ---- Clientes: nome, cpf, telefone, email ----
    private void importarClientes(List<List<String>> dados, ResultadoImportacaoDTO r) {
        int linha = 1;
        for (List<String> col : dados) {
            linha++;
            try {
                String nome = get(col, 0);
                if (nome.isBlank()) { erro(r, linha, "nome é obrigatório"); continue; }
                String cpf = get(col, 1);
                if (!cpf.isBlank() && clienteRepository.existsByCpf(cpf)) { erro(r, linha, "CPF já existe: " + cpf); continue; }
                clienteRepository.save(Cliente.builder()
                    .nome(nome).cpf(blankToNull(cpf)).telefone(get(col, 2)).email(blankToNull(get(col, 3)))
                    .ativo(true).build());
                r.setImportados(r.getImportados() + 1);
            } catch (Exception e) { erro(r, linha, e.getMessage()); }
        }
    }

    // ---- Produtos: codigo, nome, categoria, precoCompra, precoVenda, quantidade ----
    private void importarProdutos(List<List<String>> dados, ResultadoImportacaoDTO r) {
        int linha = 1;
        for (List<String> col : dados) {
            linha++;
            try {
                String codigo = get(col, 0);
                String nome = get(col, 1);
                String catNome = get(col, 2);
                if (codigo.isBlank() || nome.isBlank()) { erro(r, linha, "código e nome são obrigatórios"); continue; }
                if (produtoRepository.existsByCodigo(codigo)) { erro(r, linha, "código já existe: " + codigo); continue; }

                Categoria categoria = categoriaRepository.findByNome(catNome).orElse(null);
                if (categoria == null) { erro(r, linha, "categoria não encontrada: " + catNome); continue; }

                BigDecimal precoCompra = parseDecimal(get(col, 3), "preço de compra");
                BigDecimal precoVenda = parseDecimal(get(col, 4), "preço de venda");
                long qtd = parseLongOrZero(get(col, 5));

                Produto p = Produto.builder()
                    .codigo(codigo).nome(nome).categoria(categoria)
                    .precoCompra(precoCompra).precoVenda(precoVenda)
                    .custoFrete(BigDecimal.ZERO).custoEmbalagem(BigDecimal.ZERO).custoTaxas(BigDecimal.ZERO)
                    .quantidadeEstoque(qtd).estoqueMinimo(0L)
                    .status(Produto.StatusProduto.ATIVO).build();
                p.setCustoTotal(p.calcularCustoTotal());
                produtoRepository.save(p);
                r.setImportados(r.getImportados() + 1);
            } catch (Exception e) { erro(r, linha, e.getMessage()); }
        }
    }

    // ---- Estoque: codigoProduto, quantidade (entrada) ----
    private void importarEstoque(List<List<String>> dados, ResultadoImportacaoDTO r) {
        int linha = 1;
        for (List<String> col : dados) {
            linha++;
            try {
                String codigo = get(col, 0);
                if (codigo.isBlank()) { erro(r, linha, "código do produto é obrigatório"); continue; }
                Produto p = produtoRepository.findByCodigo(codigo).orElse(null);
                if (p == null) { erro(r, linha, "produto não encontrado: " + codigo); continue; }
                long qtd = parseLong(get(col, 1), "quantidade");
                estoqueService.entrada(p.getId(), qtd, "Importação de estoque", null);
                r.setImportados(r.getImportados() + 1);
            } catch (Exception e) { erro(r, linha, e.getMessage()); }
        }
    }

    // ---- Leitura de arquivo (XLSX/XLS via POI, CSV manual) ----
    private List<List<String>> lerArquivo(MultipartFile arquivo) throws Exception {
        String nome = arquivo.getOriginalFilename() != null ? arquivo.getOriginalFilename().toLowerCase() : "";
        if (nome.endsWith(".csv")) {
            return lerCsv(arquivo.getInputStream());
        }
        return lerExcel(arquivo.getInputStream());
    }

    private List<List<String>> lerExcel(InputStream is) throws Exception {
        List<List<String>> linhas = new ArrayList<>();
        try (Workbook wb = WorkbookFactory.create(is)) {
            Sheet sheet = wb.getSheetAt(0);
            DataFormatter fmt = new DataFormatter();
            for (Row row : sheet) {
                List<String> col = new ArrayList<>();
                int last = row.getLastCellNum();
                for (int c = 0; c < last; c++) {
                    Cell cell = row.getCell(c, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    col.add(fmt.formatCellValue(cell).trim());
                }
                linhas.add(col);
            }
        }
        return linhas;
    }

    private List<List<String>> lerCsv(InputStream is) throws Exception {
        List<List<String>> linhas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String linha;
            String delim = null;
            while ((linha = br.readLine()) != null) {
                if (delim == null) delim = linha.contains(";") ? ";" : ",";
                List<String> col = new ArrayList<>();
                for (String parte : linha.split(delim, -1)) col.add(parte.trim());
                linhas.add(col);
            }
        }
        return linhas;
    }

    private String get(List<String> col, int i) {
        return i < col.size() && col.get(i) != null ? col.get(i).trim() : "";
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    private BigDecimal parseDecimal(String v, String campo) {
        if (v.isBlank()) throw new RuntimeException(campo + " é obrigatório");
        String normalizado;
        if (v.contains(".") && v.contains(",")) {
            // formato pt-BR: ponto = milhar, vírgula = decimal (ex: 1.234,56)
            normalizado = v.replace(".", "").replace(",", ".");
        } else {
            // só vírgula como decimal, ou já com ponto decimal
            normalizado = v.replace(",", ".");
        }
        try {
            return new BigDecimal(normalizado);
        } catch (NumberFormatException e) {
            throw new RuntimeException(campo + " inválido: " + v);
        }
    }

    private long parseLong(String v, String campo) {
        if (v.isBlank()) throw new RuntimeException(campo + " é obrigatório");
        try {
            return Long.parseLong(v.replaceAll("[^0-9-]", ""));
        } catch (NumberFormatException e) {
            throw new RuntimeException(campo + " inválido: " + v);
        }
    }

    private long parseLongOrZero(String v) {
        if (v.isBlank()) return 0L;
        try { return Long.parseLong(v.replaceAll("[^0-9-]", "")); } catch (NumberFormatException e) { return 0L; }
    }

    private void erro(ResultadoImportacaoDTO r, int linha, String msg) {
        r.getErros().add("Linha " + linha + ": " + msg);
    }

    // ---- Templates de importação (RF23) ----
    @Autowired
    private com.semijoiaserp.exportacao.ExportacaoService exportacaoService;

    public byte[] gerarTemplate(String entidade) {
        List<String> headers;
        List<Object> exemplo;
        switch (entidade.toLowerCase()) {
            case "categorias" -> {
                headers = List.of("nome", "descricao");
                exemplo = List.of("Brincos Especiais", "Linha premium");
            }
            case "clientes" -> {
                headers = List.of("nome", "cpf", "telefone", "email");
                exemplo = List.of("Maria Souza", "12345678901", "65999990000", "maria@email.com");
            }
            case "produtos" -> {
                headers = List.of("codigo", "nome", "categoria", "precoCompra", "precoVenda", "quantidade");
                exemplo = List.of("BR-001", "Brinco Argola", "Brincos", "8.50", "29.90", "20");
            }
            case "estoque" -> {
                headers = List.of("codigoProduto", "quantidade");
                exemplo = List.of("BR-001", "50");
            }
            default -> throw new IllegalArgumentException("Template não disponível para: " + entidade);
        }
        List<List<Object>> linhas = new ArrayList<>();
        linhas.add(exemplo);
        return exportacaoService.gerar("Template_" + entidade, headers, linhas);
    }
}
