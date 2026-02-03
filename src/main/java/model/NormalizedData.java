package model;

public class NormalizedData {
    private String data;
    private String registroAns;
    private String cdConta;
    private String descricao;
    private Double valor;

    public NormalizedData(String data, String registroAns, String cdConta, String descricao, Double valor) {
        this.data = data;
        this.registroAns = registroAns;
        this.cdConta = cdConta;
        this.descricao = descricao;
        this.valor = valor;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getRegistroAns() {
        return registroAns;
    }

    public void setRegistroAns(String registroAns) {
        this.registroAns = registroAns;
    }

    public String getCdConta() {
        return cdConta;
    }

    public void setCdConta(String cdConta) {
        this.cdConta = cdConta;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }
}
