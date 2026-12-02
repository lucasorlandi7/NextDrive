package br.edu.unoesc.nextdrive.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import br.edu.unoesc.nextdrive.model.Categoria;
import br.edu.unoesc.nextdrive.model.StatusVeiculo;
import br.edu.unoesc.nextdrive.model.Veiculo;

/**
 * Salva, lista, busca, muda a situação e exclui veículos no banco.
 */
@Component
public class VeiculoDAO {

    private Connection connection;

    private String select = "select v.*, c.nome as categoria_nome, c.valor_diaria "
            + "from veiculo v join categoria c on c.id = v.categoria_id ";

    public VeiculoDAO() {
        connection = SingleConnection.getConnection();
    }

    /**
     * Salva um veículo novo. Ele começa como disponível.
     *
     * @param veiculo o veículo que será salvo
     * @return true se salvou, false se deu erro (por exemplo, placa repetida)
     */
    public boolean salvar(Veiculo veiculo) {
        try {
            String sql = "insert into veiculo (placa, modelo, ano, quilometragem, status, categoria_id) values (?, ?, ?, ?, 'DISPONIVEL', ?)";
            PreparedStatement insert = connection.prepareStatement(sql);
            insert.setString(1, veiculo.getPlaca());
            insert.setString(2, veiculo.getModelo());
            insert.setInt(3, veiculo.getAno());
            insert.setInt(4, veiculo.getQuilometragem());
            insert.setInt(5, veiculo.getCategoria().getId());
            insert.execute();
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
     * Lista todos os veículos.
     *
     * @return a lista de veículos
     * @throws Exception se der erro no banco
     */
    public List<Veiculo> listar() throws Exception {
        List<Veiculo> lista = new ArrayList<Veiculo>();
        PreparedStatement statement = connection.prepareStatement(select + "order by v.id");
        ResultSet resultado = statement.executeQuery();
        while (resultado.next()) {
            lista.add(montar(resultado));
        }
        connection.commit();
        return lista;
    }

    /**
     * Busca um veículo pelo código.
     *
     * @param id o código do veículo
     * @return o veículo, ou null se não existir
     * @throws Exception se der erro no banco
     */
    public Veiculo buscar(int id) throws Exception {
        Veiculo veiculo = null;
        PreparedStatement statement = connection.prepareStatement(select + "where v.id = " + id);
        ResultSet resultado = statement.executeQuery();
        if (resultado.next()) {
            veiculo = montar(resultado);
        }
        connection.commit();
        return veiculo;
    }

    /**
     * Muda a situação do veículo, só entre DISPONIVEL e MANUTENCAO.
     * Um veículo que está LOCADO não é alterado.
     *
     * @param id       o código do veículo
     * @param situacao a nova situação
     * @return true se mudou, false se não deu
     */
    public boolean mudarSituacao(int id, StatusVeiculo situacao) {
        try {
            String sql = "update veiculo set status = ? where id = ? and status <> 'LOCADO'";
            PreparedStatement update = connection.prepareStatement(sql);
            update.setString(1, situacao.name());
            update.setInt(2, id);
            update.execute();
            connection.commit();
            return update.getUpdateCount() > 0;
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
     * Exclui um veículo pelo código.
     *
     * @param id o código do veículo
     * @return true se excluiu, false se não deu (por exemplo, o veículo já foi alugado)
     */
    public boolean excluir(int id) {
        try {
            String sql = "delete from veiculo where id = " + id;
            PreparedStatement delete = connection.prepareStatement(sql);
            delete.execute();
            connection.commit();
            return delete.getUpdateCount() > 0;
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
     * Passa uma linha do banco para um objeto Veiculo, com a categoria dentro.
     *
     * @param resultado a linha do banco
     * @return o veículo
     * @throws SQLException se der erro ao ler a linha
     */
    private Veiculo montar(ResultSet resultado) throws SQLException {
        Categoria categoria = new Categoria();
        categoria.setId(resultado.getInt("categoria_id"));
        categoria.setNome(resultado.getString("categoria_nome"));
        categoria.setValorDiaria(resultado.getBigDecimal("valor_diaria"));

        Veiculo veiculo = new Veiculo();
        veiculo.setId(resultado.getInt("id"));
        veiculo.setPlaca(resultado.getString("placa"));
        veiculo.setModelo(resultado.getString("modelo"));
        veiculo.setAno(resultado.getInt("ano"));
        veiculo.setQuilometragem(resultado.getInt("quilometragem"));
        veiculo.setStatus(StatusVeiculo.valueOf(resultado.getString("status")));
        veiculo.setCategoria(categoria);
        return veiculo;
    }
}
