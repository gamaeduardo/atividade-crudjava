package com.fatec.sistemamudancas.controller.pagina;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fatec.sistemamudancas.entity.ClienteEntity;
import com.fatec.sistemamudancas.entity.OrcamentoEntity;
import com.fatec.sistemamudancas.service.ClienteService;
import com.fatec.sistemamudancas.service.OrcamentoService;

/**
 * Controller apenas para as telas Thymeleaf de orçamentos.
 * A API REST continua disponível em /orcamentoapi.
 */
@Controller
@RequestMapping("/orcamentos")
public class OrcamentoPaginaController {

    private final OrcamentoService orcamentoService;
    private final ClienteService clienteService;

    public OrcamentoPaginaController(OrcamentoService orcamentoService, ClienteService clienteService) {
        this.orcamentoService = orcamentoService;
        this.clienteService = clienteService;
    }

    // Tela inicial: http://localhost:8080/orcamentos
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("orcamentos", orcamentoService.procurar());
        model.addAttribute("nomesClientes", nomesClientes());
        return "orcamentos";
    }

    // Exibe o formulário de um novo orçamento.
    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("orcamento", new OrcamentoEntity());
        model.addAttribute("edicao", false);
        adicionarClientes(model);
        return "orcamento-form";
    }

    // Formulário HTML envia POST; a API REST continua usando os métodos originais.
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("orcamento") OrcamentoEntity orcamento,
            Model model, RedirectAttributes redirect) {

        String erro = validarCamposBasicos(orcamento);

        if (erro != null) {
            model.addAttribute("erro", erro);
            model.addAttribute("edicao", false);
            adicionarClientes(model);
            return "orcamento-form";
        }

        try {
            orcamentoService.salvar(orcamento);
            redirect.addFlashAttribute("mensagem", "Orçamento cadastrado com sucesso.");
            return "redirect:/orcamentos";
        } catch (RuntimeException ex) {
            model.addAttribute("erro", "Não foi possível cadastrar. Verifique os dados informados.");
            model.addAttribute("edicao", false);
            adicionarClientes(model);
            return "orcamento-form";
        }
    }

    // Carrega o orçamento existente para preencher o formulário.
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            OrcamentoEntity orcamento = orcamentoService.buscarPorId(id);

            if (orcamento == null) {
                redirect.addFlashAttribute("erro", "Orçamento não encontrado.");
                return "redirect:/orcamentos";
            }

            model.addAttribute("orcamento", orcamento);
            model.addAttribute("edicao", true);
            adicionarClientes(model);
            return "orcamento-form";
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("erro", "Orçamento não encontrado.");
            return "redirect:/orcamentos";
        }
    }

    // O formulário utiliza POST para atualizar, sem alterar o PUT da API REST.
    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Integer id,
            @ModelAttribute("orcamento") OrcamentoEntity orcamento,
            Model model, RedirectAttributes redirect) {

        String erro = validarCamposBasicos(orcamento);

        if (erro != null) {
            orcamento.setIdOrcamento(id);
            model.addAttribute("erro", erro);
            model.addAttribute("edicao", true);
            adicionarClientes(model);
            return "orcamento-form";
        }

        try {
            OrcamentoEntity atualizado = orcamentoService.atualizar(id, orcamento);

            if (atualizado == null) {
                redirect.addFlashAttribute("erro", "Orçamento não encontrado.");
            } else {
                redirect.addFlashAttribute("mensagem", "Orçamento atualizado com sucesso.");
            }

            return "redirect:/orcamentos";
        } catch (RuntimeException ex) {
            orcamento.setIdOrcamento(id);
            model.addAttribute("erro",
                    "Não foi possível atualizar. Verifique se o orçamento existe e se os dados são válidos.");
            model.addAttribute("edicao", true);
            adicionarClientes(model);
            return "orcamento-form";
        }
    }

    // Exclusão via formulário HTML. DELETE /orcamentoapi/{id} permanece igual.
    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            if (orcamentoService.excluir(id)) {
                redirect.addFlashAttribute("mensagem", "Orçamento excluído com sucesso.");
            } else {
                redirect.addFlashAttribute("erro", "Orçamento não encontrado.");
            }
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir o orçamento informado.");
        }

        return "redirect:/orcamentos";
    }

    private void adicionarClientes(Model model) {
        model.addAttribute("clientes", clienteService.procurar());
    }

    private Map<Integer, String> nomesClientes() {
        Map<Integer, String> nomes = new LinkedHashMap<>();

        for (ClienteEntity cliente : clienteService.procurar()) {
            nomes.put(cliente.getIdCliente(), cliente.getNomeCliente());
        }

        return nomes;
    }

    // Validação simples para formulários: não altera a Entity nem a API REST.
    private String validarCamposBasicos(OrcamentoEntity orcamento) {
        if (orcamento.getIdCliente() == null) {
            return "Selecione o cliente do orçamento.";
        }

        if (clienteService.buscarPorId(orcamento.getIdCliente()) == null) {
            return "O cliente informado não existe.";
        }

        if (orcamento.getEnderecoDestino() == null || orcamento.getEnderecoDestino().isBlank()) {
            return "Informe o endereço de destino.";
        }

        if (orcamento.getValorEstimado() == null || orcamento.getValorEstimado() < 0) {
            return "Informe um valor estimado válido.";
        }

        if (orcamento.getDataOrcamento() == null) {
            return "Informe a data do orçamento.";
        }

        return null;
    }

}
