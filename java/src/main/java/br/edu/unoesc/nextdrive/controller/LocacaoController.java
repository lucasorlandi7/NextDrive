package br.edu.unoesc.nextdrive.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.nextdrive.dao.ClienteDAO;
import br.edu.unoesc.nextdrive.dao.LocacaoDAO;
import br.edu.unoesc.nextdrive.dao.PagamentoDAO;
import br.edu.unoesc.nextdrive.dao.VeiculoDAO;
import br.edu.unoesc.nextdrive.model.Cliente;
import br.edu.unoesc.nextdrive.model.Locacao;
import br.edu.unoesc.nextdrive.model.Pagamento;
import br.edu.unoesc.nextdrive.model.PagamentoCartao;
import br.edu.unoesc.nextdrive.model.PagamentoPix;
import br.edu.unoesc.nextdrive.model.Reserva;
import br.edu.unoesc.nextdrive.model.StatusLocacao;
import br.edu.unoesc.nextdrive.model.Veiculo;

/**
 * Recebe os pedidos do site sobre locações: listar, alugar e devolver pagando.
 */
@RestController
public class LocacaoController {

    @Autowired
    private LocacaoDAO locacaoDAO;

    @Autowired
    private ClienteDAO clienteDAO;

    @Autowired
    private VeiculoDAO veiculoDAO;

    @Autowired
    private PagamentoDAO pagamentoDAO;

    /**
     * Lista as locações. Cada item traz a locação e o texto do pagamento (vazio se ainda não pagou).
     *
     * @return a lista com a locação e o pagamento de cada uma
     * @throws Exception se der erro no banco
     */
    @GetMapping(value = "/locacoes")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> listar() throws Exception {
        List<Map<String, Object>> lista = new ArrayList<Map<String, Object>>();
        for (Locacao locacao : locacaoDAO.listar()) {
            String pagamento = "";
            for (Pagamento p : pagamentoDAO.listarPorLocacao(locacao.getId())) {
                pagamento = p.descrever();
            }
            Map<String, Object> item = new HashMap<String, Object>();
            item.put("locacao", locacao);
            item.put("pagamento", pagamento);
            lista.add(item);
        }
        return new ResponseEntity<List<Map<String, Object>>>(lista, HttpStatus.OK);
    }

    /**
     * Aluga um veículo para um cliente. Confere o cliente, o veículo, as datas e a CNH.
     *
     * @param clienteId   o código do cliente
     * @param veiculoId   o código do veículo
     * @param dataRetirada o dia da retirada (aaaa-mm-dd)
     * @param dataDevolucao o dia previsto para a devolução (aaaa-mm-dd)
     * @return a mensagem de sucesso (com a estimativa) ou de erro
     * @throws Exception se der erro no banco
     */
    @PostMapping(value = "/locacoes")
    @ResponseBody
    public ResponseEntity<String> alugar(@RequestParam(value = "clienteId", defaultValue = "0") int clienteId,
            @RequestParam(value = "veiculoId", defaultValue = "0") int veiculoId, @RequestParam("dataRetirada") String dataRetirada,
            @RequestParam("dataDevolucao") String dataDevolucao) throws Exception {
        if (dataRetirada.isEmpty() || dataDevolucao.isEmpty()) {
            return new ResponseEntity<String>("Informe as duas datas.", HttpStatus.BAD_REQUEST);
        }
        Cliente cliente = clienteDAO.buscar(clienteId);
        Veiculo veiculo = veiculoDAO.buscar(veiculoId);
        LocalDate retirada = LocalDate.parse(dataRetirada);
        LocalDate devolucao = LocalDate.parse(dataDevolucao);

        if (cliente == null) {
            return new ResponseEntity<String>("Escolha o cliente.", HttpStatus.BAD_REQUEST);
        }
        if (veiculo == null || !veiculo.estaDisponivel()) {
            return new ResponseEntity<String>("O veículo não está disponível.", HttpStatus.BAD_REQUEST);
        }
        if (retirada.isBefore(LocalDate.now())) {
            return new ResponseEntity<String>("A data de retirada não pode ser no passado.", HttpStatus.BAD_REQUEST);
        }
        if (!devolucao.isAfter(retirada)) {
            return new ResponseEntity<String>("A devolução precisa ser depois da retirada.", HttpStatus.BAD_REQUEST);
        }
        if (!cliente.cnhValidaEm(devolucao)) {
            return new ResponseEntity<String>("A CNH do cliente vence antes da devolução.", HttpStatus.BAD_REQUEST);
        }
        if (!locacaoDAO.alugar(cliente, veiculo, retirada, devolucao)) {
            return new ResponseEntity<String>("Não foi possível registrar o aluguel.", HttpStatus.BAD_REQUEST);
        }
        Reserva reserva = new Reserva(cliente, veiculo.getCategoria(), retirada, devolucao);
        return new ResponseEntity<String>("Aluguel registrado. Estimativa: R$ " + reserva.estimativa(),
                HttpStatus.CREATED);
    }

    /**
     * Devolve o veículo e já paga: calcula o valor final (com multa de atraso),
     * encerra a locação e registra o pagamento, por cartão ou Pix.
     *
     * @param id            o código da locação
     * @param quilometragem a quilometragem do carro na devolução
     * @param dataDevolucao o dia da devolução (aaaa-mm-dd)
     * @param forma         CARTAO ou PIX
     * @param detalhe       a bandeira do cartão ou o txid do Pix
     * @return a mensagem de sucesso (com o valor final) ou de erro
     * @throws Exception se der erro no banco
     */
    @PutMapping(value = "/locacoes/{id}/devolucao")
    @ResponseBody
    public ResponseEntity<String> devolver(@PathVariable("id") int id,
            @RequestParam(value = "quilometragem", defaultValue = "-1") int quilometragem, @RequestParam("dataDevolucao") String dataDevolucao,
            @RequestParam("forma") String forma, @RequestParam("detalhe") String detalhe) throws Exception {
        if (dataDevolucao.isEmpty()) {
            return new ResponseEntity<String>("Informe a data da devolução.", HttpStatus.BAD_REQUEST);
        }
        Locacao locacao = locacaoDAO.buscar(id);
        LocalDate devolucao = LocalDate.parse(dataDevolucao);

        if (locacao == null || locacao.getStatus() != StatusLocacao.ABERTA) {
            return new ResponseEntity<String>("Locação não encontrada ou já devolvida.", HttpStatus.BAD_REQUEST);
        }
        if (quilometragem < locacao.getKmSaida()) {
            return new ResponseEntity<String>(
                    "A quilometragem não pode ser menor que a da saída (" + locacao.getKmSaida() + ").",
                    HttpStatus.BAD_REQUEST);
        }
        if (devolucao.isBefore(locacao.getDataRetirada())) {
            return new ResponseEntity<String>("A devolução não pode ser antes da retirada.", HttpStatus.BAD_REQUEST);
        }
        if (!forma.equals("CARTAO") && !forma.equals("PIX")) {
            return new ResponseEntity<String>("Escolha a forma de pagamento.", HttpStatus.BAD_REQUEST);
        }
        if (detalhe.trim().isEmpty()) {
            return new ResponseEntity<String>("Informe a bandeira do cartão ou o código da transação Pix.",
                    HttpStatus.BAD_REQUEST);
        }

        locacao.encerrar(quilometragem, devolucao);
        if (!locacaoDAO.devolver(locacao)) {
            return new ResponseEntity<String>("Não foi possível registrar a devolução.", HttpStatus.BAD_REQUEST);
        }

        Pagamento pagamento;
        if (forma.equals("CARTAO")) {
            pagamento = new PagamentoCartao(id, locacao.getValorFinal(), detalhe.trim());
        } else {
            pagamento = new PagamentoPix(id, locacao.getValorFinal(), detalhe.trim());
        }
        if (!pagamentoDAO.salvar(pagamento)) {
            return new ResponseEntity<String>("Veículo devolvido, mas o pagamento não foi registrado.",
                    HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<String>(
                "Devolução registrada. Valor final: R$ " + locacao.getValorFinal() + ". Pago com: "
                        + pagamento.descrever(), HttpStatus.OK);
    }
}
