package br.edu.unoesc.nextdrive.dao;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Faz a conexão com o banco PostgreSQL. Só existe uma conexão, usada por todos os DAOs.
 * Se a sua senha ou a porta forem diferentes, troque nas variáveis abaixo.
 */
public class SingleConnection {

    private static String url = "jdbc:postgresql://localhost:5432/nextdrive";
    private static String user = "postgres";
    private static String password = "POSTEGRE";
    private static Connection connection = null;

    static {
        conectar();
    }

    public SingleConnection() {
        conectar();
    }

    /**
     * Abre a conexão com o banco, se ela ainda não estiver aberta.
     */
    private static void conectar() {
        try {
            if (connection == null) {
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(url, user, password);
                connection.setAutoCommit(false);
                System.out.println("Conectou com sucesso.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Devolve a conexão aberta.
     *
     * @return a conexão com o banco
     */
    public static Connection getConnection() {
        return connection;
    }
}
