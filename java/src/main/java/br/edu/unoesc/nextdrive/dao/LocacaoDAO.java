package br.edu.unoesc.nextdrive.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import br.edu.unoesc.nextdrive.model.Cliente;
import br.edu.unoesc.nextdrive.model.Locacao;
import br.edu.unoesc.nextdrive.model.Reserva;
import br.edu.unoesc.nextdrive.model.StatusLocacao;
import br.edu.unoesc.nextdrive.model.Veiculo;

/**
 * Salva, lista e busca locações no banco. Alugar e devolver mexem em mais de uma tabela.
 */
@Component
public class LocacaoDAO {

    private Connection connection;
    private ReservaDAO reservaDAO = new ReservaDAO();
    private VeiculoDAO veiculoDAO = new VeiculoDAO();

    public LocacaoDAO() {
        connection = SingleConnection.getConnection();
    }

    /**
     * Registra o aluguel. Cria a reserva (já efetivada), cria a locação e deixa o veículo LOCADO.
     * Se algum passo der erro, nada é salvo.
     *
     * @param cliente     quem está alugando
     * @param veiculo     o veículo escolhido
     * @param retirada    o dia da retirada
     * @param devolucao   o dia previsto para a devolução
     * @return true se deu certo
     */
    public boolean alugar(Cliente cliente, Veiculo veiculo, LocalDate retirada, LocalDate devolucao) {
        try {
            String sqlReserva = "insert into reserva (cliente_id, categoria_id, data_retirada_prevista, data_devolucao_prevista, status) values (?, ?, ?, ?, 'EFETIVADA')";
            PreparedStatement insertReserva = connection.prepareStatement(sqlReserva);
            insertReserva.setInt(1, cliente.getId());
            insertReserva.setInt(2, veiculo.getCategoria().getId());
            insertReserva.setDate(3, Date.valueOf(retirada));
            insertReserva.setDate(4, Date.valueOf(devolucao));
            insertReserva.execute();

            String sqlLocacao = "insert into locacao (reserva_id, veiculo_id, data_retirada, km_saida) values (currval('reserva_id_seq'), ?, ?, ?)";
            PreparedStatement insertLocacao = connection.prepareStatement(sqlLocacao);
            insertLocacao.setInt(1, veiculo.getId());
            insertLocacao.setDate(2, Date.valueOf(retirada));
            insertLocacao.setInt(3, veiculo.getQuilometragem());
            insertLocacao.execute();

            String sqlVeiculo = "update veiculo set status = 'LOCADO' where id = ? and status = 'DISPONIVEL'";
            PreparedStatement updateVeiculo = connection.prepareStatement(sqlVeiculo);
            updateVeiculo.setInt(1, veiculo.getId());
            updateVeiculo.execute();
            if (updateVeiculo.getUpdateCount() == 0) {
                connection.rollback();
                return false;
            }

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
     * Registra a devolução. Salva os dados da devolução na locação e deixa o veículo
     * DISPONIVEL, com a quilometragem nova. Se algum passo der erro, nada é salvo.
     *
     * @param locacao a locação que já foi encerrada com o método encerrar
     * @return true se deu certo
     */
    public boolean devolver(Locacao locacao) {
        try {
            String sqlLocacao = "update locacao set data_devolucao_real = ?, km_chegada = ?, valor_final = ?, status = 'ENCERRADA' where id = ?";
            PreparedStatement updateLocacao = connection.prepareStatement(sqlLocacao);
            updateLocacao.setDate(1, Date.valueOf(locacao.getDataDevolucaoReal()));
            updateLocacao.setInt(2, locacao.getKmChegada());
            updateLocacao.setBigDecimal(3, locacao.getValorFinal());
            updateLocacao.setInt(4, locacao.getId());
            updateLocacao.execute();

            String sqlVeiculo = "update veiculo set quilometragem = ?, status = 'DISPONIVEL' where id = ?";
            PreparedStatement updateVeiculo = connection.prepareStatement(sqlVeiculo);
            updateVeiculo.setInt(1, locacao.getKmChegada());
            updateVeiculo.setInt(2, locacao.getVeiculo().getId());
            updateVeiculo.execute();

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
     * Lista todas as locações.
     *
     * @return a lista de locações
     * @throws Exception se der erro no banco
     */
    public List<Locacao> listar() throws Exception {
        List<Integer> codigos = new ArrayList<Integer>();
        String sql = "select id from locacao order by id";
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultado = statement.executeQuery();
        while (resultado.next()) {
            codigos.add(resultado.getInt("id"));
        }
        connection.commit();

        List<Locacao> lista = new ArrayList<Locacao>();
        for (int id : codigos) {
            lista.add(buscar(id));
        }
        return lista;
    }

    /**
     * Busca uma locação pelo código, com a reserva e o veículo dentro.
     *
     * @param id o código da locação
     * @return a locação, ou null se não existir
     * @throws Exception se der erro no banco
     */
    public Locacao buscar(int id) throws Exception {
        String sql = "select * from locacao where id = " + id;
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultado = statement.executeQuery();
        if (!resultado.next()) {
            connection.commit();
            return null;
        }
        int reservaId = resultado.getInt("reserva_id");
        int veiculoId = resultado.getInt("veiculo_id");

        Locacao locacao = null;
        Reserva reserva = null;
        Veiculo veiculo = null;
        LocalDate retirada = resultado.getDate("data_retirada").toLocalDate();
        LocalDate devolucao = null;
        if (resultado.getDate("data_devolucao_real") != null) {
            devolucao = resultado.getDate("data_devolucao_real").toLocalDate();
        }
        int kmSaida = resultado.getInt("km_saida");
        Integer kmChegada = null;
        if (resultado.getObject("km_chegada") != null) {
            kmChegada = resultado.getInt("km_chegada");
        }
        java.math.BigDecimal valorFinal = resultado.getBigDecimal("valor_final");
        StatusLocacao status = StatusLocacao.valueOf(resultado.getString("status"));
        connection.commit();

        reserva = reservaDAO.buscar(reservaId);
        veiculo = veiculoDAO.buscar(veiculoId);
        locacao = new Locacao(reserva, veiculo, retirada);
        locacao.setId(id);
        locacao.setKmSaida(kmSaida);
        locacao.setDataDevolucaoReal(devolucao);
        locacao.setKmChegada(kmChegada);
        locacao.setValorFinal(valorFinal);
        locacao.setStatus(status);
        return locacao;
    }
}
