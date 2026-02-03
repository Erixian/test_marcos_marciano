package service;

import java.io.*;
import java.util.*;
import java.util.zip.*;

public class ConsolidationService {
    // Chave: CNPJ+Trimestre+Ano -> Valor: Soma das despesas
    private final Map<String, Double> summary = new HashMap<>();
    private final Map<String, String> cnpjToRazao = new HashMap<>();

    public void aggregate(String regAns, String dataRaw, Double valor, OperatorRegistryService registry) {
        // 1. Tratamento de Data Inconsistente
        String year = "9999";
        String quarter = "0T";
        try {
            if (dataRaw.contains("-")) { // Formato YYYY-MM-DD
                year = dataRaw.split("-")[0];
                int month = Integer.parseInt(dataRaw.split("-")[1]);
                quarter = ((month - 1) / 3 + 1) + "T";
            } else if (dataRaw.contains("/")) { // Formato DD/MM/YYYY
                year = dataRaw.split("/")[2];
                int month = Integer.parseInt(dataRaw.split("/")[1]);
                quarter = ((month - 1) / 3 + 1) + "T";
            }
        } catch (Exception e) {
            System.err.println("Data inconsistente ignorada: " + dataRaw);
            return;
        }

        // 2. Tratamento de Valores Zerados ou Negativos
        if (valor <= 0) {
            // Decisão: Valores negativos são estornos contábeis, devem ser subtraídos (mantidos).
            // Valores zerados são ignorados para não poluir o CSV final.
            if (valor == 0) return;
        }

        var info = registry.getInfo(regAns);
        String cnpj = info.cnpj();
        String key = cnpj + "|" + quarter + "|" + year;

        summary.put(key, summary.getOrDefault(key, 0.0) + valor);

        // 3. Tratamento de CNPJ duplicado com Razão Social diferente
        // Abordagem: Mantemos a primeira razão social encontrada (Source of Truth do Cadastro Ativo)
        cnpjToRazao.putIfAbsent(cnpj, info.razaoSocial());
    }

    public void exportToZipCsv(String outputPath) throws IOException {
        File csvFile = new File("consolidado_despesas.csv");
        try (PrintWriter pw = new PrintWriter(new FileWriter(csvFile))) {
            pw.println("CNPJ;RazaoSocial;Trimestre;Ano;ValorDespesas");

            for (Map.Entry<String, Double> entry : summary.entrySet()) {
                String[] parts = entry.getKey().split("\\|");
                String cnpj = parts[0];
                String razao = cnpjToRazao.get(cnpj);
                pw.printf("%s;%s;%s;%s;%.2f%n", cnpj, razao, parts[1], parts[2], entry.getValue());
            }
        }

        // Compactar em ZIP
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outputPath))) {
            ZipEntry ze = new ZipEntry(csvFile.getName());
            zos.putNextEntry(ze);
            byte[] bytes = java.nio.file.Files.readAllBytes(csvFile.toPath());
            zos.write(bytes, 0, bytes.length);
            zos.closeEntry();
        }
        csvFile.delete(); // Limpa arquivo temporário
    }
}