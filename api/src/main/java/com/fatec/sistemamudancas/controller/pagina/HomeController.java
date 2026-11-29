package com.fatec.sistemamudancas.controller.pagina;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.fatec.sistemamudancas.service.ClienteService;
import com.fatec.sistemamudancas.service.MudancaService;
import com.fatec.sistemamudancas.service.OrcamentoService;

/**
 * Página inicial com atalhos para as três telas de cadastro.
 */
@Controller
public class HomeController {

    private final ClienteService clienteService;
    private final OrcamentoService orcamentoService;
    private final MudancaService mudancaService;

    public HomeController(ClienteService clienteService,
            OrcamentoService orcamentoService,
            MudancaService mudancaService) {
        this.clienteService = clienteService;
        this.orcamentoService = orcamentoService;
        this.mudancaService = mudancaService;
    }

    @GetMapping({ "/", "/index" })
    public String index(Model model) {
        model.addAttribute("totalClientes", clienteService.procurar().size());
        model.addAttribute("totalOrcamentos", orcamentoService.procurar().size());
        model.addAttribute("totalMudancas", mudancaService.procurar().size());
        return "index";
    }

}
