import service.*;

import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        // 1. Instancia os serviços de apoio
        AnsCrawlerService crawler = new AnsCrawlerService();
        DownloadService downloader = new DownloadService();

        // 2. Instancia o Consolidador e o Registro de Operadoras
        ConsolidationService consolidator = new ConsolidationService();
        OperatorRegistryService registry = new OperatorRegistryService();

        // 3. Instancia o Processador passando as dependências (Consolidador e Registro)
        FileProcessorService processor = new FileProcessorService(consolidator, registry);

        String outputFolder = "./downloads_ans";

        try {
            System.out.println("=== ETAPA 1.1: CARREGANDO CADASTRO E BUSCANDO ARQUIVOS ===");
            // Carrega o mapeamento de CNPJs primeiro
            registry.loadRegistry();

            // Busca os links dos últimos 3 trimestres
            List<String> filesToDownload = crawler.findLastThreeQuartersLinks();

            if (filesToDownload.isEmpty()) {
                System.out.println("Nenhum arquivo encontrado para download.");
                return;
            }

            System.out.println("\n=== ETAPA 1.2: DOWNLOAD E PROCESSAMENTO INCREMENTAL ===");

            for (String fileUrl : filesToDownload) {
                // Download
                downloader.downloadFile(fileUrl, outputFolder);

                String fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
                String localFilePath = outputFolder + "/" + fileName;

                // Processamento (isso já chama o consolidator.aggregate internamente)
                processor.processFile(localFilePath);

                System.out.println("Arquivo processado: " + fileName);
                System.out.println("--------------------------------------------------");
            }

            System.out.println("\n=== ETAPA 1.3: CONSOLIDAÇÃO FINAL E EXPORTAÇÃO ===");
            // Gera o arquivo ZIP final com todos os dados agregados e limpos
            consolidator.exportToZipCsv("consolidado_despesas.zip");

            System.out.println("\n=== PROCESSO CONCLUÍDO COM SUCESSO ===");
            System.out.println("Arquivo gerado: consolidado_despesas.zip");

        } catch (Exception e) {
            System.err.println("ERRO CRÍTICO NO PROCESSO: " + e.getMessage());
            e.printStackTrace();
        }
    }
}