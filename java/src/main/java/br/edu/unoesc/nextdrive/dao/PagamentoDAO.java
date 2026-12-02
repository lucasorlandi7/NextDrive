package br.edu.unoesc.nextdrive.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import br.edu.unoesc.nextdrive.model.Pagamento;
import br.edu.unoesc.nextdrive.model.PagamentoCartao;
import br.edu.unoesc.nextdrive.model.PagamentoPix;

/**
 * Salva e lista os pagamentos das locações.
 */
@Component
public class PagamentoDAO {

    private Connection connection;

    public PagamentoDAO() {
        connection = SingleConnection.getConnection();
    }

    /**
     * Salva um pagamento. Se com ele a locação ficar toda paga, a locação passa para PAGA.
     *
     * @param pagamento o pagamento, por cartão ou por Pix
     * @return true se salvou
     */
    public boolean salvar(Pagamento pagamento) {
        try {
            String bandeira = null;
            String txid = null;
            if (pagamento instanceof PagamentoCartao) {
                bandeira = ((PagamentoCartao) pagamento).getBandeira();
            } else {
                txid = ((PagamentoPix) pagamento).getTxid();
            }

            String sql = "insert into pagamento (locacao_id, tipo, valor, bandeira, txid) values (?, ?, ?, ?, ?)";
            PreparedStatement insert = connection.prepareStatement(sql);
            insert.setInt(1, pagamento.getLocacaoId());
            insert.setString(2, pagamento.getTipo());
            insert.setBigDecimal(3, pagamento.getValor());
            insert.setString(4, bandeira);
            insert.setString(5, txid);
            insert.execute();

            String sqlPaga = "update locacao set status = 'PAGA' where id = ? and valor_final <= "
                    + "(select coalesce(sum(valor), 0) from pagamento where locacao_id = ?)";
            PreparedStatement update = connection.prepareStatement(sqlPaga);
            update.setInt(1, pagamento.getLocacaoId());
            update.setInt(2, pagamento.getLocacaoId());
            update.execute();

            connection.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            try {
                connection.rollback();
            } catch (SQLException e1) {
                e1.printStackTrace();
            }
            return false;
        }
    }

    /**
     * Lista os pagamentos de uma locação.
     *
     * @param locacaoId o código da locação
     * @return a lista de pagamentos, do mais antigo para o mais novo
     * @throws Exception se der erro no banco
     */
    public List<Pagamento> listarPorLocacao(int locacaoId) throws Exception {
        List<Pagamento> lista = new ArrayList<Pagamento>();
        String sql = "select * from pagamento where locacao_id = " + locacaoId + " order by id";
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultado = statement.executeQuery();
        while (resultado.next()) {
            Pagamento pagamento;
            if (resultado.getString("tipo").equals("CARTAO")) {
                pagamento = new PagamentoCartao(locacaoId, resultado.getBigDecimal("valor"),
                        resultado.getString("bandeira"));
            } else {
                pagamento = new PagamentoPix(locacaoId, resultado.getBigDecimal("valor"),
                        resultado.getString("txid"));
            }
            pagamento.setId(resultado.getInt("id"));
            pagamento.setDataPagamento(resultado.getTimestamp("data_pagamento").toLocalDateTime());
            lista.add(pagamento);
        }
        connection.commit();
        return lista;
    }
}
