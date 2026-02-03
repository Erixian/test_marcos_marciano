package service;

import org.apache.poi.ss.usermodel.*;

import org.apache.poi.ss.usermodel.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class FileProcessorService {

    private final NormalizationService normalizationService = new NormalizationService();
    // Novas dependências para conseguir consolidar os dados
    private final ConsolidationService consolidationService;
    private final OperatorRegistryService operatorRegistry;

    // Construtor atualizado para receber as dependências
    public FileProcessorService(ConsolidationService consolidator, OperatorRegistryService registry) {
        this.consolidationService = consolidator;
        this.operatorRegistry = registry;
    }

    public void processFile(String filePath) {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(filePath))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String fileName = entry.getName().toLowerCase();

                if (fileName.endsWith(".csv") || fileName.endsWith(".txt")) {
                    processStreamingText(zis);
                } else if (fileName.endsWith(".xlsx")) {
                    processStreamingExcel(zis);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao processar ZIP: " + e.getMessage());
        }
    }

    private void processStreamingText(InputStream is) throws IOException {
        // Usamos ISO_8859_1 pois é o padrão da maioria dos CSVs da ANS
        BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.ISO_8859_1));
        String headerLine = br.readLine();
        if (headerLine == null) return;

        String separator = headerLine.contains(";") ? ";" : ",";
        Map<String, Integer> columnMap = normalizationService.mapHeaders(headerLine.split(separator));

        String line;
        while ((line = br.readLine()) != null) {
            String[] columns = line.replace("\"", "").split(separator, -1);
            extractAndFilter(columns, columnMap);
        }
    }

    private void processStreamingExcel(InputStream is) {
        try {
            Workbook workbook = WorkbookFactory.create(is);
            Sheet sheet = workbook.getSheetAt(0);

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) return;

            String[] headers = new String[headerRow.getLastCellNum()];
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i);
                headers[i] = cell != null ? cell.toString() : "";
            }
            Map<String, Integer> columnMap = normalizationService.mapHeaders(headers);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                String[] rowData = new String[row.getLastCellNum()];
                for (int i = 0; i < row.getLastCellNum(); i++) {
                    rowData[i] = getCellValue(row.getCell(i));
                }
                extractAndFilter(rowData, columnMap);
            }
        } catch (Exception e) {
            System.err.println("Erro no Excel: " + e.getMessage());
        }
    }

    private void extractAndFilter(String[] data, Map<String, Integer> map) {
        try {
            Integer idxData = map.getOrDefault("DATA", map.get("DT_DATA"));
            Integer idxRegAns = map.getOrDefault("REG_ANS", map.get("NR_REG_ANS"));
            Integer idxConta = map.getOrDefault("CD_CONTA_CONTABIL", -1);
            Integer idxDesc = map.getOrDefault("DESCRICAO", -1);
            Integer idxValor = map.getOrDefault("VL_SALDO_FINAL", -1);

            if (idxConta == -1 || idxValor == -1) return;

            String cdConta = data[idxConta];
            String descricao = data[idxDesc];

            if (normalizationService.isEventosOuSinistros(cdConta, descricao)) {
                String dataRegistro = (idxData != null && idxData < data.length) ? data[idxData] : "N/A";
                String regAns = (idxRegAns != null && idxRegAns < data.length) ? data[idxRegAns] : "N/A";

                // Tratamento de valor: remove ponto de milhar e troca vírgula por ponto decimal
                String valorLimpo = data[idxValor].replace(".", "").replace(",", ".");
                Double valor = Double.parseDouble(valorLimpo);

                // ENVIANDO PARA A CONSOLIDAÇÃO (ETAPA 1.3)
                consolidationService.aggregate(regAns, dataRegistro, valor, operatorRegistry);
            }
        } catch (Exception e) {
            // Ignora linhas com erro de parse para não travar o processo
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf(cell.getNumericCellValue());
        }
        return cell.toString();
    }
}