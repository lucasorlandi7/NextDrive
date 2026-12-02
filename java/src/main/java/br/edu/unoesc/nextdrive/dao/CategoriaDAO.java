package br.edu.unoesc.nextdrive.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import br.edu.unoesc.nextdrive.model.Categoria;

/**
 * Busca as categorias no banco.
 */
@Component
public class CategoriaDAO {

    private Connection connection;

    public CategoriaDAO() {
        connection = SingleConnection.getConnection();
    }

    /**
     * Lista todas as categorias.
     *
     * @return a lista de categorias
     * @throws Exception se der erro no banco
     */
    public List<Categoria> listar() throws Exception {
        List<Categoria> lista = new ArrayList<Categoria>();
        String sql = "select * from categoria order by id";
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultado = statement.executeQuery();
        while (resultado.next()) {
            Categoria categoria = new Categoria();
            categoria.setId(resultado.getInt("id"));
            categoria.setNome(resultado.getString("nome"));
            categoria.setValorDiaria(resultado.getBigDecimal("valor_diaria"));
            lista.add(categoria);
        }
        connection.commit();
        return lista;
    }
}
