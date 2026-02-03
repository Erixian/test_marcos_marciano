package service;

import java.util.HashMap;
import java.util.Map;

public class NormalizationService {

    // Identifica a posição de cada coluna baseado no cabeçalho
    public Map<String, Integer> mapHeaders(String[] headerRow) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < headerRow.length; i++) {
            String header = headerRow[i].toUpperCase().trim().replace("\"", "");
            map.put(header, i);
        }
        return map;
    }

    // Regra de Negócio: Identifica se a linha é de "Despesas com Eventos/Sinistros"
    // Geralmente, contas que começam com "411" no plano de contas da ANS
    public boolean isEventosOuSinistros(String cdConta, String descricao) {
        if (cdConta == null || descricao == null) return false;

        String desc = descricao.toUpperCase();
        return cdConta.startsWith("411") ||
                desc.contains("EVENTOS") ||
                desc.contains("SINISTROS");
    }
}