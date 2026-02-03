package service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class AnsCrawlerService {
    private static final String BASE_URL = "https://dadosabertos.ans.gov.br/FTP/PDA/demonstracoes_contabeis/";

    public List<String> findLastThreeQuartersLinks() throws IOException {
        List<String> filesToDownload = new ArrayList<>();

        List<String> years = getLinksFromUrl(BASE_URL).stream()
                .filter(link -> link.matches("\\d{4}/"))
                .sorted(Collections.reverseOrder())
                .toList();

        for (String yearFolder : years) {
            if (filesToDownload.size() >= 3) break;

            String yearUrl = BASE_URL + yearFolder;
            System.out.println("Verificando pasta do ano: " + yearFolder);

            // 2. Dentro do ano, busca arquivos que comecem com 1T, 2T, 3T ou 4T e terminem em .zip ou .csv
            /*List<String> quartersInYear = getLinksFromUrl(yearUrl).stream()
                    .filter(link -> link.matches("(?i)[1-4]T\\d{4}\\.(zip|csv)"))
                    .sorted(Collections.reverseOrder()) // Garante que 4T venha antes de 1T
                    .collect(Collectors.toList());*/

            List<String> quartersInYear = new ArrayList<>();
            List<String> linksFromUrl = getLinksFromUrl(yearUrl);

            for(String link : linksFromUrl) {
                if(link.matches("(?i)[1-4]T\\d{4}\\.(zip|csv)")) {
                    quartersInYear.add(link);
                }
            }
            quartersInYear.sort(Collections.reverseOrder());

            for (String quarterFile : quartersInYear) {
                if (filesToDownload.size() < 3) {
                    filesToDownload.add(yearUrl + quarterFile);
                    System.out.println("  -> Encontrado: " + quarterFile);
                }
            }
        }

        return filesToDownload;
    }

    private List<String> getLinksFromUrl(String url) throws IOException {
        Document doc = Jsoup.connect(url).get();
        Elements links = doc.select("a[href]");
        List<String> result = new ArrayList<>();

        for (Element link : links) {
            String href = link.attr("href");
            if (!href.contains("?C=") && !href.equals("../") && !href.startsWith("/")) {
                result.add(href);
            }
        }
        return result;
    }
}
