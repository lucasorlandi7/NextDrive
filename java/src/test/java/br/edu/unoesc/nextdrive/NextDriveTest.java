package br.edu.unoesc.nextdrive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.Test;

import br.edu.unoesc.nextdrive.dao.CategoriaDAO;
import br.edu.unoesc.nextdrive.dao.ClienteDAO;
import br.edu.unoesc.nextdrive.dao.LocacaoDAO;
import br.edu.unoesc.nextdrive.dao.VeiculoDAO;
import br.edu.unoesc.nextdrive.model.Categoria;
import br.edu.unoesc.nextdrive.model.Cliente;
import br.edu.unoesc.nextdrive.model.Locacao;
import br.edu.unoesc.nextdrive.model.Pagamento;
import br.edu.unoesc.nextdrive.model.PagamentoCartao;
import br.edu.unoesc.nextdrive.model.PagamentoPix;
import br.edu.unoesc.nextdrive.model.Reserva;
import br.edu.unoesc.nextdrive.model.Veiculo;

/**
 * Testes do Next Drive. Os testes do banco só listam os dados e mostram na tela.
 */
public class NextDriveTest {

    /**
     * Monta uma locação de teste, com diária de 100 reais.
     */
    private Locacao montarLocacao(LocalDate retirada, LocalDate devolucaoPrevista) {
        Categoria categoria = new Categoria(1, "Econômico", new BigDecimal("100.00"));
        Cliente cliente = new Cliente("Ana", "11122233344", "ana@x.com", "49999990001", "12345678901",
                LocalDate.of(2030, 1, 1));
        Reserva reserva = new Reserva(cliente, categoria, retirada, devolucaoPrevista);
        Veiculo veiculo = new Veiculo("ABC1D23", "Fiat Mobi", 2023, 1000, categoria);
        return new Locacao(reserva, veiculo, retirada);
    }

    /**
     * Mostra o valor final de uma locação de 3 dias, devolvida no dia certo.
     */
    @Test
    public void testValorSemAtraso() {
        Locacao locacao = montarLocacao(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4));
        System.out.println("Valor sem atraso (esperado 300.00): " + locacao.calcularValorFinal(LocalDate.of(2026, 12, 4)));
    }

    /**
     * Mostra o valor final de uma locação de 3 dias, devolvida 2 dias depois.
     */
    @Test
    public void testValorComAtraso() {
        Locacao locacao = montarLocacao(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4));
        System.out.println("Valor com atraso (esperado 560.00): " + locacao.calcularValorFinal(LocalDate.of(2026, 12, 6)));
    }

    /**
     * Mostra o que acontece quando o carro volta no mesmo dia.
     */
    @Test
    public void testMesmoDia() {
        Locacao locacao = montarLocacao(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2));
        System.out.println("Devolvido no mesmo dia (esperado 100.00): " + locacao.calcularValorFinal(LocalDate.of(2026, 12, 1)));
    }

    /**
     * Encerra uma locação e mostra a situação, o valor e o saldo devedor.
     */
    @Test
    public void testEncerrar() {
        Locacao locacao = montarLocacao(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4));
        locacao.encerrar(1500, LocalDate.of(2026, 12, 4));
        System.out.println("Situação (esperado ENCERRADA): " + locacao.getStatus());
        System.out.println("Valor final (esperado 300.00): " + locacao.getValorFinal());
        System.out.println("Saldo devedor depois de pagar 100.00 (esperado 200.00): "
                + locacao.saldoDevedor(new BigDecimal("100.00")));
    }

    /**
     * Mostra a estimativa de uma reserva e o cancelamento dela.
     */
    @Test
    public void testReserva() {
        Categoria categoria = new Categoria(1, "Econômico", new BigDecimal("100.00"));
        Cliente cliente = new Cliente();
        Reserva reserva = new Reserva(cliente, categoria, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4));
        System.out.println("Estimativa (esperado 300.00): " + reserva.estimativa());
        System.out.println("Cancelou? (esperado true): " + reserva.cancelar());
        System.out.println("Cancelou de novo? (esperado false): " + reserva.cancelar());
    }

    /**
     * Mostra se a CNH vale em duas datas diferentes.
     */
    @Test
    public void testCnh() {
        Cliente cliente = new Cliente();
        cliente.setCnhValidade(LocalDate.of(2026, 1, 1));
        System.out.println("CNH vale em 31/12/2025? (esperado true): " + cliente.cnhValidaEm(LocalDate.of(2025, 12, 31)));
        System.out.println("CNH vale em 02/01/2026? (esperado false): " + cliente.cnhValidaEm(LocalDate.of(2026, 1, 2)));
    }

    /**
     * Mostra a descrição dos dois tipos de pagamento.
     */
    @Test
    public void testPagamentos() {
        Pagamento cartao = new PagamentoCartao(1, new BigDecimal("100.00"), "Visa");
        Pagamento pix = new PagamentoPix(1, new BigDecimal("100.00"), "TX123");
        System.out.println(cartao.getTipo() + ": " + cartao.descrever());
        System.out.println(pix.getTipo() + ": " + pix.descrever());
    }

    /**
     * Lista os clientes que estão no banco.
     */
    @Test
    public void testListarClientes() throws Exception {
        ClienteDAO clienteDAO = new ClienteDAO();
        List<Cliente> clientes = clienteDAO.listar();
        for (Cliente cliente : clientes) {
            System.out.println(cliente.getId() + " - " + cliente.getNome() + " - " + cliente.getCpf());
        }
    }

    /**
     * Lista as categorias e os veículos que estão no banco.
     */
    @Test
    public void testListarVeiculos() throws Exception {
        CategoriaDAO categoriaDAO = new CategoriaDAO();
        for (Categoria categoria : categoriaDAO.listar()) {
            System.out.println(categoria.getNome() + " - R$ " + categoria.getValorDiaria());
        }
        VeiculoDAO veiculoDAO = new VeiculoDAO();
        for (Veiculo veiculo : veiculoDAO.listar()) {
            System.out.println(veiculo.getPlaca() + " - " + veiculo.getModelo() + " - " + veiculo.getStatus());
        }
    }

    /**
     * Lista as locações que estão no banco.
     */
    @Test
    public void testListarLocacoes() throws Exception {
        LocacaoDAO locacaoDAO = new LocacaoDAO();
        for (Locacao locacao : locacaoDAO.listar()) {
            System.out.println(locacao.getId() + " - " + locacao.getVeiculo().getPlaca() + " - "
                    + locacao.getStatus() + " - R$ " + locacao.getValorFinal());
        }
    }
}
