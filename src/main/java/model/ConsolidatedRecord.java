package model;

public class ConsolidatedRecord {
    private String cnpj;
    private String razaoSocial;
    private String trimestre;
    private String ano;
    private Double valorDespesas;

    public ConsolidatedRecord(String cnpj, String razaoSocial, String trimestre, String ano, Double valorDespesas) {
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
        this.trimestre = trimestre;
        this.ano = ano;
        this.valorDespesas = valorDespesas;
    }

    public String getCnpj() { return cnpj; }
    public String getRazaoSocial() { return razaoSocial; }
    public String getTrimestre() { return trimestre; }
    public String getAno() { return ano; }
    public Double getValorDespesas() { return valorDespesas; }
}