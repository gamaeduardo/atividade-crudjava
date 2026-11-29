package com.fatec.sistemamudancas.controller.pagina;

import java.util.LinkedHashMap;
import java.util.List;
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
import com.fatec.sistemamudancas.entity.MudancaEntity;
import com.fatec.sistemamudancas.entity.OrcamentoEntity;
import com.fatec.sistemamudancas.service.ClienteService;
import com.fatec.sistemamudancas.service.MudancaService;
import com.fatec.sistemamudancas.service.OrcamentoService;

/**
 * Controller apenas para as telas Thymeleaf de mudanças.
 * A API REST continua disponível em /mudancaapi.
 */
@Controller
@RequestMapping("/mudancas")
public class MudancaPaginaController {

    private final MudancaService mudancaService;
    private final OrcamentoService orcamentoService;
    private final ClienteService clienteService;

    public MudancaPaginaController(MudancaService mudancaService,
            OrcamentoService orcamentoService,
            ClienteService clienteService) {
        this.mudancaService = mudancaService;
        this.orcamentoService = orcamentoService;
        this.clienteService = clienteService;
    }

    // Tela inicial: http://localhost:8080/mudancas
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("mudancas", mudancaService.procurar());
        adicionarOrcamentos(model);
        adicionarStatus(model);
        return "mudancas";
    }

    // Exibe o formulário de uma nova mudança.
    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("mudanca", new MudancaEntity());
        model.addAttribute("edicao", false);
        adicionarOrcamentos(model);
        adicionarStatus(model);
        return "mudanca-form";
    }

    // Formulário HTML envia POST; a API REST continua usando os métodos originais.
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("mudanca") MudancaEntity mudanca,
            Model model, RedirectAttributes redirect) {

        String erro = validarCamposBasicos(mudanca);

        if (erro != null) {
            model.addAttribute("erro", erro);
            model.addAttribute("edicao", false);
            adicionarOrcamentos(model);
            adicionarStatus(model);
            return "mudanca-form";
        }

        try {
            mudancaService.salvar(mudanca);
            redirect.addFlashAttribute("mensagem", "Mudança cadastrada com sucesso.");
            return "redirect:/mudancas";
        } catch (RuntimeException ex) {
            model.addAttribute("erro", "Não foi possível cadastrar. Verifique os dados informados.");
            model.addAttribute("edicao", false);
            adicionarOrcamentos(model);
            adicionarStatus(model);
            return "mudanca-form";
        }
    }

    // Carrega a mudança existente para preencher o formulário.
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            MudancaEntity mudanca = mudancaService.buscarPorId(id);

            if (mudanca == null) {
                redirect.addFlashAttribute("erro", "Mudança não encontrada.");
                return "redirect:/mudancas";
            }

            model.addAttribute("mudanca", mudanca);
            model.addAttribute("edicao", true);
            adicionarOrcamentos(model);
            adicionarStatus(model);
            return "mudanca-form";
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("erro", "Mudança não encontrada.");
            return "redirect:/mudancas";
        }
    }

    // O formulário utiliza POST para atualizar, sem alterar o PUT da API REST.
    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Integer id,
            @ModelAttribute("mudanca") MudancaEntity mudanca,
            Model model, RedirectAttributes redirect) {

        String erro = validarCamposBasicos(mudanca);

        if (erro != null) {
            mudanca.setIdMudanca(id);
            model.addAttribute("erro", erro);
            model.addAttribute("edicao", true);
            adicionarOrcamentos(model);
            adicionarStatus(model);
            return "mudanca-form";
        }

        try {
            MudancaEntity atualizada = mudancaService.atualizar(id, mudanca);

            if (atualizada == null) {
                redirect.addFlashAttribute("erro", "Mudança não encontrada.");
            } else {
                redirect.addFlashAttribute("mensagem", "Mudança atualizada com sucesso.");
            }

            return "redirect:/mudancas";
        } catch (RuntimeException ex) {
            mudanca.setIdMudanca(id);
            model.addAttribute("erro",
                    "Não foi possível atualizar. Verifique se a mudança existe e se os dados são válidos.");
            model.addAttribute("edicao", true);
            adicionarOrcamentos(model);
            adicionarStatus(model);
            return "mudanca-form";
        }
    }

    // Exclusão via formulário HTML. DELETE /mudancaapi/{id} permanece igual.
    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            if (mudancaService.excluir(id)) {
                redirect.addFlashAttribute("mensagem", "Mudança excluída com sucesso.");
            } else {
                redirect.addFlashAttribute("erro", "Mudança não encontrada.");
            }
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir a mudança informada.");
        }

        return "redirect:/mudancas";
    }

    private void adicionarOrcamentos(Model model) {
        Map<Integer, String> nomesClientes = new LinkedHashMap<>();

        for (ClienteEntity cliente : clienteService.procurar()) {
            nomesClientes.put(cliente.getIdCliente(), cliente.getNomeCliente());
        }

        List<OrcamentoEntity> listaOrcamentos = orcamentoService.procurar();
        Map<Integer, String> descricoes = new LinkedHashMap<>();

        for (OrcamentoEntity orcamento : listaOrcamentos) {
            String nomeCliente = nomesClientes.getOrDefault(
                    orcamento.getIdCliente(), "Cliente " + orcamento.getIdCliente());

            descricoes.put(orcamento.getIdOrcamento(),
                    "#" + orcamento.getIdOrcamento() + " - " + nomeCliente
                            + " (" + orcamento.getEnderecoDestino() + ")");
        }

        model.addAttribute("orcamentos", listaOrcamentos);
        model.addAttribute("descricoesOrcamentos", descricoes);
    }

    private void adicionarStatus(Model model) {
        model.addAttribute("statusNomes", Map.of(
                1, "Agendada",
                2, "Em andamento",
                3, "Concluída",
                4, "Cancelada"));

        model.addAttribute("statusClasses", Map.of(
                1, "agendada",
                2, "andamento",
                3, "concluida",
                4, "cancelada"));
    }

    // Validação simples para formulários: não altera a Entity nem a API REST.
    private String validarCamposBasicos(MudancaEntity mudanca) {
        if (mudanca.getIdOrcamento() == null) {
            return "Selecione o orçamento da mudança.";
        }

        if (orcamentoService.buscarPorId(mudanca.getIdOrcamento()) == null) {
            return "O orçamento informado não existe.";
        }

        if (mudanca.getDataMudanca() == null) {
            return "Informe a data da mudança.";
        }

        if (mudanca.getStatus() == null || mudanca.getStatus() < 1 || mudanca.getStatus() > 4) {
            return "Selecione um status válido para a mudança.";
        }

        return null;
    }

}
