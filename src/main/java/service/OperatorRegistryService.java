package service;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class OperatorRegistryService {
    private final Map<String, OperatorInfo> registry = new HashMap<>();

    public void loadRegistry() throws IOException {
        String url = "https://dadosabertos.ans.gov.br/FTP/PDA/operadoras_de_plano_de_saude_ativas/Relatorio_cadop.csv";
        System.out.println("Carregando Cadastro de Operadoras para mapeamento de CNPJ...");

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new URL(url).openStream(), StandardCharsets.ISO_8859_1))) {
            String line;
            br.readLine(); // Pula cabeçalho
            while ((line = br.readLine()) != null) {
                String[] cols = line.split(";", -1);
                if (cols.length > 2) {
                    String regAns = cols[0].replace("\"", "").trim();
                    String cnpj = cols[1].replace("\"", "").trim();
                    String razao = cols[2].replace("\"", "").trim();
                    registry.put(regAns, new OperatorInfo(cnpj, razao));
                }
            }
        }
    }

    public OperatorInfo getInfo(String regAns) {
        return registry.getOrDefault(regAns, new OperatorInfo("00000000000000", "OPERADORA DESCONHECIDA"));
    }

    public static record OperatorInfo(String cnpj, String razaoSocial) {}
}