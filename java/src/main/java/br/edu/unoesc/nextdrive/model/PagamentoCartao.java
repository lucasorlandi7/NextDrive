package br.edu.unoesc.nextdrive.model;

import java.math.BigDecimal;

/**
 * Pagamento feito com cartão. Guarda a bandeira do cartão.
 */
public class PagamentoCartao extends Pagamento {

    private String bandeira;

    public PagamentoCartao(int locacaoId, BigDecimal valor, String bandeira) {
        super(locacaoId, valor);
        this.bandeira = bandeira;
    }

    public String getBandeira() {
        return bandeira;
    }

    @Override
    public String getTipo() {
        return "CARTAO";
    }

    @Override
    public String descrever() {
        return "Cartão " + bandeira;
    }
}
