package br.edu.unoesc.nextdrive.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import br.edu.unoesc.nextdrive.model.Cliente;

/**
 * Salva, lista, busca e exclui clientes no banco.
 */
@Component
public class ClienteDAO {

    private Connection connection;

    public ClienteDAO() {
        connection = SingleConnection.getConnection();
    }

    /**
     * Salva um cliente novo.
     *
     * @param cliente o cliente que será salvo
     * @return true se salvou, false se deu erro (por exemplo, CPF repetido)
     */
    public boolean salvar(Cliente cliente) {
        try {
            String sql = "insert into cliente (nome, cpf, email, telefone, cnh_numero, cnh_validade) values (?, ?, ?, ?, ?, ?)";
            PreparedStatement insert = connection.prepareStatement(sql);
            insert.setString(1, cliente.getNome());
            insert.setString(2, cliente.getCpf());
            insert.setString(3, cliente.getEmail());
            insert.setString(4, cliente.getTelefone());
            insert.setString(5, cliente.getCnhNumero());
            insert.setDate(6, Date.valueOf(cliente.getCnhValidade()));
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
     * Lista todos os clientes.
     *
     * @return a lista de clientes
     * @throws Exception se der erro no banco
     */
    public List<Cliente> listar() throws Exception {
        List<Cliente> lista = new ArrayList<Cliente>();
        String sql = "select * from cliente order by id";
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultado = statement.executeQuery();
        while (resultado.next()) {
            lista.add(montar(resultado));
        }
        connection.commit();
        return lista;
    }

    /**
     * Busca um cliente pelo código.
     *
     * @param id o código do cliente
     * @return o cliente, ou null se não existir
     * @throws Exception se der erro no banco
     */
    public Cliente buscar(int id) throws Exception {
        Cliente cliente = null;
        String sql = "select * from cliente where id = " + id;
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultado = statement.executeQuery();
        if (resultado.next()) {
            cliente = montar(resultado);
        }
        connection.commit();
        return cliente;
    }

    /**
     * Exclui um cliente pelo código.
     *
     * @param id o código do cliente
     * @return true se excluiu, false se não deu (por exemplo, o cliente já tem aluguel)
     */
    public boolean excluir(int id) {
        try {
            String sql = "delete from cliente where id = " + id;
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
     * Passa uma linha do banco para um objeto Cliente.
     *
     * @param resultado a linha do banco
     * @return o cliente
     * @throws SQLException se der erro ao ler a linha
     */
    private Cliente montar(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setId(resultado.getInt("id"));
        cliente.setNome(resultado.getString("nome"));
        cliente.setCpf(resultado.getString("cpf"));
        cliente.setEmail(resultado.getString("email"));
        cliente.setTelefone(resultado.getString("telefone"));
        cliente.setCnhNumero(resultado.getString("cnh_numero"));
        cliente.setCnhValidade(resultado.getDate("cnh_validade").toLocalDate());
        return cliente;
    }
}
