package br.edu.unoesc.nextdrive.model;

import java.math.BigDecimal;

/**
 * Pagamento feito com Pix. Guarda o código da transação (txid).
 */
public class PagamentoPix extends Pagamento {

    private String txid;

    public PagamentoPix(int locacaoId, BigDecimal valor, String txid) {
        super(locacaoId, valor);
        this.txid = txid;
    }

    public String getTxid() {
        return txid;
    }

    @Override
    public String getTipo() {
        return "PIX";
    }

    @Override
    public String descrever() {
        return "Pix (txid " + txid + ")";
    }
}
