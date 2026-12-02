import dto.AgendamentoRequest;
import dto.AgendamentoResponse;
import dto.LocacaoRequest;
import dto.LocacaoResponse;
import dto.ProdutoRequest;
import dto.ProdutoResponse;
import dto.UsuarioRequest;
import dto.UsuarioResponse;
import enums.Cargo;
import enums.Disponibilidade;
import exception.RegraDeNegocioException;
import repository.IAgendamentoRepository;
import repository.ILocacaoRepository;
import repository.IProdutoRepository;
import repository.IUsuarioRepository;
import repository.Imp.AgendamentoRepository;
import repository.Imp.LocacaoRepository;
import repository.Imp.ProdutoRepository;
import repository.Imp.UsuarioRepository;
import service.AgendamentoService;
import service.CatalogoService;
import service.ContaService;
import service.EstoqueService;
import service.FinanceiroService;
import service.LocacaoService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Main {
    static final DateTimeFormatter FORMATADOR_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static IUsuarioRepository usuarioRepository = new UsuarioRepository();
    static IProdutoRepository produtoRepository = new ProdutoRepository();
    static IAgendamentoRepository agendamentoRepository = new AgendamentoRepository();
    static ILocacaoRepository locacaoRepository = new LocacaoRepository();
    static ContaService contaService = new ContaService(usuarioRepository);
    static EstoqueService estoqueService = new EstoqueService(locacaoRepository, usuarioRepository, produtoRepository, agendamentoRepository);
    static CatalogoService catalogoService = new CatalogoService(usuarioRepository, produtoRepository);
    static AgendamentoService agendamentoService = new AgendamentoService(agendamentoRepository, produtoRepository, usuarioRepository);
    static LocacaoService locacaoService = new LocacaoService(locacaoRepository, produtoRepository, usuarioRepository);
    static FinanceiroService financeiroService = new FinanceiroService(usuarioRepository, locacaoRepository, produtoRepository);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n== MENU ==");
            System.out.println("1- Cadastrar");
            System.out.println("2- Login");
            System.out.println("0- Sair");
            int opcaoMenuPrincipal = lerInteiro(scanner);
            try {
                if (opcaoMenuPrincipal == 1) {
                    System.out.println("O usuario precisa ser seu nome e sobrenome");
                    System.out.print("Usuario: ");
                    String nomeUsuario = scanner.nextLine().trim();
                    System.out.println("A senha deve conter 4 digitos.");
                    System.out.print("Senha: ");
                    String senhaUsuario = scanner.nextLine();
                    UsuarioRequest cadastroRequest = new UsuarioRequest(nomeUsuario, senhaUsuario);
                    UsuarioResponse usuarioCadastrado = contaService.cadastrarClienteOuProprietario(cadastroRequest);
                    System.out.println("Cadastrado como " + usuarioCadastrado.getPerfil() + "!");
                    abrirArea(usuarioCadastrado, scanner);
                } else if (opcaoMenuPrincipal == 2) {
                    System.out.print("Usuario: ");
                    String nomeUsuario = scanner.nextLine().trim();
                    System.out.print("Senha: ");
                    String senhaUsuario = scanner.nextLine();
                    UsuarioRequest loginRequest = new UsuarioRequest(nomeUsuario, senhaUsuario);
                    UsuarioResponse usuarioLogado = contaService.login(loginRequest);
                    abrirArea(usuarioLogado, scanner);
                } else if (opcaoMenuPrincipal == 0) {
                    System.out.println("Voce saiu");
                    return;
                } else {
                    System.out.println("Opcao invalida");
                }
            } catch (Exception excecao) {
                System.out.println("Erro: " + excecao.getMessage());
            }
        }
    }
    static int lerInteiro(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException excecao) {
            return -1;
        }
    }
    static LocalDate lerDataBrasileira(Scanner scanner, String mensagem) {
        System.out.print(mensagem);
        String textoData = scanner.nextLine().trim();
        try {
            return LocalDate.parse(textoData, FORMATADOR_DATA_BR);
        } catch (DateTimeParseException excecao) {
            throw new RegraDeNegocioException("Data inválida. Utilize o formato dd/mm/aaaa (ex: 25/12/2026).");
        }
    }
    static void abrirArea(UsuarioResponse usuarioLogado, Scanner scanner) {
        System.out.printf("\n== AREA DO %s ==\n", usuarioLogado.getCargo().name());
        System.out.println("Bem-vindo, " + usuarioLogado.getNome());
        switch (usuarioLogado.getCargo()) {
            case PROPRIETARIO -> menuProprietario(usuarioLogado, scanner);
            case COLABORADOR  -> menuColaborador(usuarioLogado, scanner);
            case CLIENTE      -> menuCliente(usuarioLogado, scanner);
        }
    }
    static List<ProdutoResponse> listarProdutosNumerados(boolean apenasDisponiveis) {
        List<ProdutoResponse> todasAsPecas = catalogoService.buscarPecas();
        List<ProdutoResponse> pecasFiltradas = new ArrayList<>();
        for (ProdutoResponse produto : todasAsPecas) {
            if (!apenasDisponiveis || produto.getDisponibilidade() == Disponibilidade.DISPONIVEL) {
                pecasFiltradas.add(produto);
            }
        }
        if (pecasFiltradas.isEmpty()) {
            System.out.println("Nenhuma peça encontrada.");
            return pecasFiltradas;
        }
        for (int indice = 0; indice < pecasFiltradas.size(); indice++) {
            ProdutoResponse produto = pecasFiltradas.get(indice);
            String textoStatus = apenasDisponiveis ? "" : " | " + produto.getDisponibilidade();
            System.out.printf("[%d] %s | Tipo: %s | Cor: %s | Tam: %d | R$ %.2f%s\n",
                    (indice + 1), produto.getNome(), produto.getTipo(), produto.getCor(), produto.getTamanho(), produto.getPreco(), textoStatus);
        }
        return pecasFiltradas;
    }
    static ProdutoResponse selecionarProduto(Scanner scanner, boolean apenasDisponiveis, String mensagem) {
        List<ProdutoResponse> listaProdutos = listarProdutosNumerados(apenasDisponiveis);
        if (listaProdutos.isEmpty()) {
            throw new RegraDeNegocioException("Não há peças para selecionar.");
        }
        System.out.print(mensagem);
        int numeroEscolhido = lerInteiro(scanner);
        if (numeroEscolhido < 1 || numeroEscolhido > listaProdutos.size()) {
            throw new RegraDeNegocioException("Número de peça inválido.");
        }
        ProdutoResponse produtoEscolhido = listaProdutos.get(numeroEscolhido - 1);
        return catalogoService.buscarProduto(produtoEscolhido.getId());
    }
    static List<String> selecionarMultiplosIdsProdutos(Scanner scanner, boolean apenasDisponiveis, int limiteMaximoPecas) {
        List<ProdutoResponse> listaProdutos = listarProdutosNumerados(apenasDisponiveis);
        if (listaProdutos.isEmpty()) {
            throw new RegraDeNegocioException("Não há peças disponíveis.");
        }
        System.out.printf("Digite os números das peças (até %d, separados por vírgula): ", limiteMaximoPecas);
        String entradaUsuario = scanner.nextLine();
        List<String> idsProdutosSelecionados = new ArrayList<>();
        for (String numeroTexto : entradaUsuario.split(",")) {
            if (numeroTexto.isBlank()) continue;
            int numeroEscolhido;
            try {
                numeroEscolhido = Integer.parseInt(numeroTexto.trim());
            } catch (NumberFormatException excecao) {
                throw new RegraDeNegocioException("Entrada inválida: '" + numeroTexto.trim() + "'. Digite apenas os números da lista.");
            }
            if (numeroEscolhido < 1 || numeroEscolhido > listaProdutos.size()) {
                throw new RegraDeNegocioException("Peça número " + numeroEscolhido + " não existe na lista.");
            }
            ProdutoResponse produtoSelecionado = listaProdutos.get(numeroEscolhido - 1);
            idsProdutosSelecionados.add(produtoSelecionado.getId());
        }
        return idsProdutosSelecionados;
    }
    static Disponibilidade selecionarDisponibilidade(Scanner scanner) {
        Disponibilidade[] opcoesDisponibilidade = Disponibilidade.values();
        System.out.println("Disponibilidade:");
        for (int indice = 0; indice < opcoesDisponibilidade.length; indice++) {
            System.out.printf("[%d] %s\n", (indice + 1), opcoesDisponibilidade[indice]);
        }
        System.out.print("Escolha: ");
        int numeroEscolhido = lerInteiro(scanner);
        if (numeroEscolhido < 1 || numeroEscolhido > opcoesDisponibilidade.length) {
            throw new RegraDeNegocioException("Opção de disponibilidade inválida.");
        }
        return opcoesDisponibilidade[numeroEscolhido - 1];
    }
    static void menuProprietario(UsuarioResponse proprietarioLogado, Scanner scanner) {
        while (true) {
            System.out.println("\n--- MENU PROPRIETARIO ---");
            System.out.println("1- Cadastrar colaborador");
            System.out.println("2- Excluir colaborador");
            System.out.println("3- Cadastrar peças");
            System.out.println("4- Alterar peças");
            System.out.println("5- Excluir peças");
            System.out.println("6- Ver Agendamentos");
            System.out.println("7- Visualizar Contratos no Financeiro");
            System.out.println("0- Deslogar");
            int opcaoProprietario = lerInteiro(scanner);
            try {
                switch (opcaoProprietario) {
                    case 1 -> {
                        System.out.print("Nome do colaborador: ");
                        String nomeColaborador = scanner.nextLine().trim();
                        System.out.print("Senha do colaborador: ");
                        String senhaColaborador = scanner.nextLine();

                        UsuarioRequest colaboradorRequest = new UsuarioRequest(nomeColaborador, senhaColaborador, Cargo.COLABORADOR);
                        contaService.cadastrarColaborador(colaboradorRequest, proprietarioLogado.getId());
                        System.out.println("Colaborador cadastrado!");
                    }
                    case 2 -> {
                        System.out.print("Nome do colaborador a excluir: ");
                        String nomeColaboradorExcluir = scanner.nextLine().trim();
                        contaService.excluirColaborador(nomeColaboradorExcluir, proprietarioLogado.getId());
                        System.out.println("Colaborador excluido!");
                    }
                    case 3 -> {
                        System.out.print("Nome da peça: ");
                        String nomePeca = scanner.nextLine().trim();
                        System.out.print("Preço: ");
                        double precoPeca = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                        System.out.print("Cor: ");
                        String corPeca = scanner.nextLine().trim();
                        System.out.print("Tamanho: ");
                        int tamanhoPeca = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Tipo: ");
                        String tipoPeca = scanner.nextLine().trim();

                        ProdutoRequest produtoRequest = new ProdutoRequest(nomePeca, precoPeca, corPeca, tamanhoPeca, tipoPeca, Disponibilidade.DISPONIVEL);
                        ProdutoResponse produtoCadastrado = estoqueService.cadastrarProduto(produtoRequest, proprietarioLogado.getId());
                        System.out.println("Peça '" + produtoCadastrado.getNome() + "' cadastrada!");
                    }
                    case 4 -> {
                        ProdutoResponse produtoEscolhido = selecionarProduto(scanner, false, "Número da peça a alterar: ");
                        System.out.println("Editando: " + produtoEscolhido.getNome());

                        System.out.print("Novo nome: ");
                        String novoNome = scanner.nextLine().trim();
                        System.out.print("Novo preço: ");
                        double novoPreco = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                        System.out.print("Nova cor: ");
                        String novaCor = scanner.nextLine().trim();
                        System.out.print("Novo tamanho: ");
                        int novoTamanho = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Novo tipo: ");
                        String novoTipo = scanner.nextLine().trim();
                        Disponibilidade novaDisponibilidade = selecionarDisponibilidade(scanner);

                        ProdutoRequest produtoAtualizadoRequest = new ProdutoRequest(novoNome, novoPreco, novaCor, novoTamanho, novoTipo, novaDisponibilidade);
                        estoqueService.modificarPeca(produtoEscolhido.getId(), produtoAtualizadoRequest, proprietarioLogado.getId());
                        System.out.println("Peça alterada!");
                    }
                    case 5 -> {
                        ProdutoResponse produtoEscolhido = selecionarProduto(scanner, false, "Número da peça a excluir: ");
                        estoqueService.excluirPeca(produtoEscolhido.getId(), proprietarioLogado.getId());
                        System.out.println("Peça excluída!");
                    }
                    case 6 -> {
                        List<AgendamentoResponse> todosAgendamentos = agendamentoService.listarTodos(proprietarioLogado.getId());
                        if (todosAgendamentos.isEmpty()) {
                            System.out.println("Nenhum agendamento.");
                        } else {
                            for (AgendamentoResponse agendamento : todosAgendamentos) {
                                System.out.println("Cliente: " + agendamento.getNomeCliente()
                                        + " | Data: " + agendamento.getData().format(FORMATADOR_DATA_BR) + " " + agendamento.getHora()
                                        + " | Status: " + agendamento.getStatus()
                                        + " | Atendente: " + agendamento.getNomeFuncionario()
                                        + " | Peças: " + String.join(", ", agendamento.getNomesPecas()));
                            }
                        }
                    }
                    case 7 -> {
                        List<LocacaoResponse> contratosFinanceiro = financeiroService.visualizarContratos(proprietarioLogado.getId());
                        if (contratosFinanceiro.isEmpty()) {
                            System.out.println("Nenhum contrato enviado ao financeiro.");
                        } else {
                            for (LocacaoResponse contratoLocacao : contratosFinanceiro) {
                                System.out.printf("Contrato: %s | Cliente: %s | Peça: %s | Retirada: %s | Devolução: %s | Vendedor: %s | Valor: R$ %.2f\n",
                                        contratoLocacao.getId(),
                                        contratoLocacao.getNomeCliente(),
                                        contratoLocacao.getNomePeca(),
                                        contratoLocacao.getDataEnvio().format(FORMATADOR_DATA_BR),
                                        contratoLocacao.getDataDevolucao().format(FORMATADOR_DATA_BR),
                                        contratoLocacao.getNomeVendedor(),
                                        contratoLocacao.getPreco());
                            }
                        }
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Opcao invalida!");
                }
            } catch (Exception excecao) {
                System.out.println("Erro: " + excecao.getMessage());
            }
        }
    }
    static void menuColaborador(UsuarioResponse colaboradorLogado, Scanner scanner) {
        while (true) {
            System.out.println("\n--- MENU COLABORADOR ---");
            System.out.println("1- Ver peças");
            System.out.println("2- Ver agendamentos");
            System.out.println("3- Confirmar agendamento");
            System.out.println("4- Cancelar agendamento");
            System.out.println("5- Ver locações");
            System.out.println("6- Confirmar locação");
            System.out.println("7- Cancelar locação");
            System.out.println("8- Enviar contrato ao financeiro");
            System.out.println("0- Deslogar");
            int opcaoColaborador = lerInteiro(scanner);
            try {
                switch (opcaoColaborador) {
                    case 1 -> listarProdutosNumerados(false);
                    case 2 -> {
                        for (AgendamentoResponse agendamento : agendamentoService.listarTodos(colaboradorLogado.getId())) {
                            System.out.println(agendamento.getId() + " | Cliente: " + agendamento.getNomeCliente()
                                    + " | " + agendamento.getData().format(FORMATADOR_DATA_BR) + " " + agendamento.getHora()
                                    + " | Status: " + agendamento.getStatus()
                                    + " | Peças: " + String.join(", ", agendamento.getNomesPecas()));
                        }
                    }
                    case 3 -> {
                        System.out.print("ID do agendamento: ");
                        String idAgendamento = scanner.nextLine().trim();
                        agendamentoService.confirmar(idAgendamento, colaboradorLogado.getId());
                        System.out.println("Agendamento confirmado!");
                    }
                    case 4 -> {
                        System.out.print("ID do agendamento: ");
                        String idAgendamento = scanner.nextLine().trim();
                        agendamentoService.cancelar(idAgendamento, colaboradorLogado.getId());
                        System.out.println("Agendamento cancelado!");
                    }
                    case 5 -> {
                        for (LocacaoResponse locacao : locacaoService.listarTodas(colaboradorLogado.getId())) {
                            System.out.printf("%s | Cliente: %s | Peça: %s | Retirada: %s | Devolução: %s | R$ %.2f | Status: %s\n",
                                    locacao.getId(),
                                    locacao.getNomeCliente(),
                                    locacao.getNomePeca(),
                                    locacao.getDataEnvio().format(FORMATADOR_DATA_BR),
                                    locacao.getDataDevolucao().format(FORMATADOR_DATA_BR),
                                    locacao.getPreco(),
                                    locacao.getStatus());
                        }
                    }
                    case 6 -> {
                        System.out.print("ID da locação: ");
                        String idLocacao = scanner.nextLine().trim();
                        locacaoService.confirmar(idLocacao, colaboradorLogado.getId());
                        System.out.println("Locação confirmada!");
                    }
                    case 7 -> {
                        System.out.print("ID da locação: ");
                        String idLocacao = scanner.nextLine().trim();
                        locacaoService.cancelar(idLocacao, colaboradorLogado.getId());
                        System.out.println("Locação cancelada!");
                    }
                    case 8 -> {
                        System.out.print("ID da locação confirmada: ");
                        String idLocacao = scanner.nextLine().trim();
                        financeiroService.enviarContrato(idLocacao, colaboradorLogado.getId());
                        System.out.println("Contrato enviado ao financeiro!");
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Opcao invalida!");
                }
            } catch (Exception excecao) {
                System.out.println("Erro: " + excecao.getMessage());
            }
        }
    }
    static void menuCliente(UsuarioResponse clienteLogado, Scanner scanner) {
        while (true) {
            System.out.println("\n--- MENU CLIENTE ---");
            System.out.println("1- Ver peças disponíveis");
            System.out.println("2- Agendar prova de peças");
            System.out.println("3- Meus agendamentos");
            System.out.println("4- Solicitar locação de peça");
            System.out.println("5- Minhas locações");
            System.out.println("0- Deslogar");
            int opcaoCliente = lerInteiro(scanner);
            try {
                switch (opcaoCliente) {
                    case 1 -> listarProdutosNumerados(true);
                    case 2 -> {
                        List<String> idsProdutosSelecionados = selecionarMultiplosIdsProdutos(scanner, true, 3);
                        LocalDate dataAgendamento = lerDataBrasileira(scanner, "Data (dd/mm/aaaa): ");
                        System.out.print("Hora (hh:mm): ");
                        LocalTime horaAgendamento = LocalTime.parse(scanner.nextLine().trim());

                        AgendamentoRequest agendamentoRequest = new AgendamentoRequest(clienteLogado.getId(), idsProdutosSelecionados, dataAgendamento, horaAgendamento);
                        AgendamentoResponse agendamentoCriado = agendamentoService.agendar(agendamentoRequest);
                        System.out.println("Agendamento criado para " + agendamentoCriado.getData().format(FORMATADOR_DATA_BR) + " às " + agendamentoCriado.getHora()
                                + " (" + String.join(", ", agendamentoCriado.getNomesPecas()) + ")!");
                    }
                    case 3 -> {
                        for (AgendamentoResponse agendamentoCliente : agendamentoService.listarDoCliente(clienteLogado.getId())) {
                            System.out.println(agendamentoCliente.getData().format(FORMATADOR_DATA_BR) + " " + agendamentoCliente.getHora()
                                    + " | Status: " + agendamentoCliente.getStatus()
                                    + " | Peças: " + String.join(", ", agendamentoCliente.getNomesPecas()));
                        }
                    }
                    case 4 -> {
                        ProdutoResponse produtoEscolhido = selecionarProduto(scanner, true, "Número da peça para locação: ");
                        LocalDate dataEnvio = lerDataBrasileira(scanner, "Data de retirada/envio (dd/mm/aaaa): ");
                        LocalDate dataDevolucao = lerDataBrasileira(scanner, "Data de devolução (dd/mm/aaaa): ");

                        LocacaoRequest locacaoRequest = new LocacaoRequest(clienteLogado.getId(), produtoEscolhido.getId(), dataEnvio, dataDevolucao);
                        LocacaoResponse locacaoSolicitada = locacaoService.solicitarLocacao(locacaoRequest);
                        System.out.println("Solicitação de locação criada para: " + locacaoSolicitada.getNomePeca()
                                + " (" + locacaoSolicitada.getDataEnvio().format(FORMATADOR_DATA_BR)
                                + " até " + locacaoSolicitada.getDataDevolucao().format(FORMATADOR_DATA_BR) + ")!");
                    }
                    case 5 -> {
                        for (LocacaoResponse locacaoCliente : locacaoService.listarDoCliente(clienteLogado.getId())) {
                            System.out.printf("Peça: %s | Retirada: %s | Devolução: %s | Valor: R$ %.2f | Status: %s\n",
                                    locacaoCliente.getNomePeca(),
                                    locacaoCliente.getDataEnvio().format(FORMATADOR_DATA_BR),
                                    locacaoCliente.getDataDevolucao().format(FORMATADOR_DATA_BR),
                                    locacaoCliente.getPreco(),
                                    locacaoCliente.getStatus());
                        }
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Opcao invalida!");
                }
            } catch (Exception excecao) {
                System.out.println("Erro: " + excecao.getMessage());
            }
        }
    }
}