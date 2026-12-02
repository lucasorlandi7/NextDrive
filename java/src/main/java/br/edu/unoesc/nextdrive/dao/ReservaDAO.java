package br.edu.unoesc.nextdrive.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import br.edu.unoesc.nextdrive.model.Categoria;
import br.edu.unoesc.nextdrive.model.Cliente;
import br.edu.unoesc.nextdrive.model.Reserva;
import br.edu.unoesc.nextdrive.model.StatusReserva;

/**
 * Busca reservas no banco. A reserva é criada junto com a locação, no LocacaoDAO.
 */
public class ReservaDAO {

    private Connection connection;

    public ReservaDAO() {
        connection = SingleConnection.getConnection();
    }

    /**
     * Busca uma reserva pelo código, já com o cliente e a categoria.
     *
     * @param id o código da reserva
     * @return a reserva, ou null se não existir
     * @throws Exception se der erro no banco
     */
    public Reserva buscar(int id) throws Exception {
        Reserva reserva = null;
        String sql = "select r.*, cl.nome, cl.cpf, cl.email, cl.telefone, cl.cnh_numero, cl.cnh_validade, "
                + "ca.nome as categoria_nome, ca.valor_diaria "
                + "from reserva r join cliente cl on cl.id = r.cliente_id "
                + "join categoria ca on ca.id = r.categoria_id where r.id = " + id;
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultado = statement.executeQuery();
        if (resultado.next()) {
            Cliente cliente = new Cliente();
            cliente.setId(resultado.getInt("cliente_id"));
            cliente.setNome(resultado.getString("nome"));
            cliente.setCpf(resultado.getString("cpf"));
            cliente.setEmail(resultado.getString("email"));
            cliente.setTelefone(resultado.getString("telefone"));
            cliente.setCnhNumero(resultado.getString("cnh_numero"));
            cliente.setCnhValidade(resultado.getDate("cnh_validade").toLocalDate());

            Categoria categoria = new Categoria();
            categoria.setId(resultado.getInt("categoria_id"));
            categoria.setNome(resultado.getString("categoria_nome"));
            categoria.setValorDiaria(resultado.getBigDecimal("valor_diaria"));

            reserva = new Reserva(cliente, categoria,
                    resultado.getDate("data_retirada_prevista").toLocalDate(),
                    resultado.getDate("data_devolucao_prevista").toLocalDate());
            reserva.setId(resultado.getInt("id"));
            reserva.setStatus(StatusReserva.valueOf(resultado.getString("status")));
        }
        connection.commit();
        return reserva;
    }
}
