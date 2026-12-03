package loja.dto;

import java.util.ArrayList;
import java.util.List;

public class CompraForm {

    private List<String> produtosIds = new ArrayList<>();
    private String cep;
    private String numeroEndereco;
    private String numeroCartao;
    private String email;
    private String valorSimulado;

    public List<String> getProdutosIds() {
        return produtosIds;
    }

    public void setProdutosIds(List<String> produtosIds) {
        this.produtosIds = produtosIds;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getNumeroEndereco() {
        return numeroEndereco;
    }

    public void setNumeroEndereco(String numeroEndereco) {
        this.numeroEndereco = numeroEndereco;
    }

    public String getNumeroCartao() {
        return numeroCartao;
    }

    public void setNumeroCartao(String numeroCartao) {
        this.numeroCartao = numeroCartao;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getValorSimulado() {
        return valorSimulado;
    }

    public void setValorSimulado(String valorSimulado) {
        this.valorSimulado = valorSimulado;
    }
}
