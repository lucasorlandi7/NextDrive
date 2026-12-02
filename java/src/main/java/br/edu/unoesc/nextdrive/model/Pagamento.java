package br.edu.unoesc.nextdrive.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pagamento de uma locação. É uma classe abstrata: o pagamento é sempre por cartão ou por Pix.
 */
public abstract class Pagamento {

    private int id;
    private int locacaoId;
    private BigDecimal valor;
    private LocalDateTime dataPagamento = LocalDateTime.now();

    public Pagamento(int locacaoId, BigDecimal valor) {
        this.locacaoId = locacaoId;
        this.valor = valor;
    }

    /**
     * Diz o tipo do pagamento.
     *
     * @return CARTAO ou PIX
     */
    public abstract String getTipo();

    /**
     * Escreve o pagamento em uma frase.
     *
     * @return o texto que descreve o pagamento
     */
    public abstract String descrever();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getLocacaoId() {
        return locacaoId;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDateTime getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDateTime dataPagamento) {
        this.dataPagamento = dataPagamento;
    }
}
