import dto.ProdutoRequest;
import entity.Agendamento;
import entity.Produto;
import entity.Usuario;
import enums.Disponibilidade;
import repository.IAgendamentoRepository;
import repository.ILocacaoRepository;
import repository.IProdutoRepository;
import repository.Imp.AgendamentoRepository;
import repository.Imp.LocacaoRepository;
import repository.Imp.ProdutoRepository;
import repository.Imp.UsuarioRepository;
import service.AgendamentoService;
import service.CatalogoService;
import service.EstoqueService;
import utils.GeradorID;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Main {

    static UsuarioRepository usuarioRepository = new UsuarioRepository();
    static IProdutoRepository produtoRepository = new ProdutoRepository();
    static IAgendamentoRepository agendamentoRepository = new AgendamentoRepository();
    static ILocacaoRepository locacaoRepository = new LocacaoRepository();

    static EstoqueService estoqueService = new EstoqueService(locacaoRepository, usuarioRepository, produtoRepository, agendamentoRepository);
    static CatalogoService catalogoService = new CatalogoService(usuarioRepository, produtoRepository);
    static AgendamentoService agendamentoService = new AgendamentoService(agendamentoRepository, produtoRepository, usuarioRepository);

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UsuarioRepository repo = new UsuarioRepository();

        while(true) {

            System.out.println("== MENU ==");
            System.out.println("1- Cadastrar");
            System.out.println("2- Login");
            System.out.println("0- Sair");

            int opcaoMenuPrincipal = sc.nextInt();
            sc.nextLine();

            if(opcaoMenuPrincipal == 1){

                System.out.println("O usuario precisa ser seu nome e sobrenome");
                System.out.println("Usuario: ");
                String usuario = sc.nextLine().trim();

                System.out.println("A senha deve conter 4 digitos.");
                System.out.println("Senha: ");
                String senha = sc.nextLine();

                if (!senhaValida(senha)) {
                    System.out.println("A senha deve ter 4 digitos numericos.");
                } else if (repo.buscarPorNome(usuario) != null) {
                    System.out.println("Usuario ja existe!");
                } else {
                    Usuario novo = new Usuario(usuario, senha);
                    repo.cadastrar(novo);
                    System.out.println("Cadastrado!");
                    abrirArea(novo, sc, repo);
                }
            }
            else if(opcaoMenuPrincipal == 2){

                System.out.println("Usuario: ");
                String usuario = sc.nextLine().trim();

                System.out.println("Senha: ");
                String senha = sc.nextLine();

                Usuario encontrado = repo.buscarPorNome(usuario);

                if (encontrado != null && encontrado.getSenha().equals(senha)) {
                    abrirArea(encontrado, sc, repo);
                } else {
                    System.out.println("Usuario ou senha incorretos.");
                }

            }
            else if(opcaoMenuPrincipal == 0){
                System.out.println("Voce saiu");

                return;
            }
            else{
                System.out.println("opcao invalida");
            }
        }
    }

    static boolean senhaValida(String senha) {

        if (senha.length() != 4) {
            return false;
        }

        for (int i = 0; i < senha.length(); i++) {
            char c = senha.charAt(i);

            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    static void abrirArea(Usuario usuarioLogado, Scanner sc, UsuarioRepository repo) {

        while (true) {

            System.out.printf("== AREA DO %s\n", usuarioLogado.getCargo().toUpperCase());
            System.out.println("Bem-vindo, " + usuarioLogado.getNome());

            if (usuarioLogado.getCargo().equalsIgnoreCase("proprietario")) {

                System.out.println("1- Cadastrar funcionario");
                System.out.println("2- Excluir funcionario");
                System.out.println("3- Cadastrar peças");
                System.out.println("4- Alterar peças");
                System.out.println("5- Excluir peças");
                System.out.println("6- Ver Agendamentos");
                System.out.println("0- Deslogar");
                int opcaoEscolhidaProprietario = sc.nextInt();
                sc.nextLine();

                if (opcaoEscolhidaProprietario == 1) {

                    System.out.println("Nome do funcionario: ");
                    String nomeFuncionario = sc.nextLine().trim();

                    System.out.println("Senha do funcionario: ");
                    String senhaFuncionario = sc.nextLine();

                    if (repo.buscarPorNome(nomeFuncionario) != null) {
                        System.out.println("Usuario ja existe!");
                    }
                    else {
                        Usuario funcionario = new Usuario(GeradorID.gerarID(), nomeFuncionario, senhaFuncionario, "funcionario");
                        repo.cadastrar(funcionario);

                        System.out.println("Funcionario cadastrado!");

                    }
                } else if (opcaoEscolhidaProprietario == 2) {

                    System.out.println("Nome do funcionario a excluir: ");
                    String nomeExcluir = sc.nextLine().trim();

                    if (repo.excluirFuncionario(nomeExcluir)) {
                        System.out.println("Funcionario excluido");
                    } else {
                        System.out.println("Funcionario nao encontrado.");
                    }
                } else if (opcaoEscolhidaProprietario == 3) {
                    try {
                        System.out.println("Nome da peça: ");
                        String nome = sc.nextLine().trim();
                        System.out.println("Preço: ");
                        double preco = Double.parseDouble(sc.nextLine().trim().replace(",", "."));
                        System.out.println("Cor: ");
                        String cor = sc.nextLine().trim();
                        System.out.println("Tamanho: ");
                        int tamanho = Integer.parseInt(sc.nextLine().trim());
                        System.out.println("Tipo: ");
                        String tipo = sc.nextLine().trim();

                        ProdutoRequest req = new ProdutoRequest(nome, preco, cor, tamanho, tipo, Disponibilidade.DISPONIVEL);
                        estoqueService.cadastrarProduto(req, usuarioLogado.getId());
                        System.out.println("Peça cadastrada!");
                    } catch (Exception e) {
                        System.out.println("Erro");
                    }
                } else if (opcaoEscolhidaProprietario == 4) {
                    try {
                        for (Produto p : catalogoService.buscarPecas()) {
                            System.out.println(p.getId() + " | " + p.getNome() + " | " + p.getDisponibilidade());
                        }
                        System.out.println("ID da peça a alterar: ");
                        String idProduto = sc.nextLine().trim();

                        System.out.println("Novo nome: ");
                        String nome = sc.nextLine().trim();
                        System.out.println("Novo preço: ");
                        double preco = Double.parseDouble(sc.nextLine().trim().replace(",", "."));
                        System.out.println("Nova cor: ");
                        String cor = sc.nextLine().trim();
                        System.out.println("Novo tamanho: ");
                        int tamanho = Integer.parseInt(sc.nextLine().trim());
                        System.out.println("Novo tipo: ");
                        String tipo = sc.nextLine().trim();
                        System.out.println("Disponibilidade (DISPONIVEL / INDISPONIVEL / ALUGADO): ");
                        Disponibilidade disp = Disponibilidade.valueOf(sc.nextLine().trim().toUpperCase());

                        ProdutoRequest req = new ProdutoRequest(nome, preco, cor, tamanho, tipo, disp);
                        estoqueService.modificarPeca(idProduto, req, usuarioLogado.getId());
                        System.out.println("Peça alterada!");
                    } catch (Exception e) {
                        System.out.println("Erro");
                    }
                } else if (opcaoEscolhidaProprietario == 5) {
                    try {
                        for (Produto produto : catalogoService.buscarPecas()) {
                            System.out.println(produto.getId() + " | " + produto.getNome());
                        }
                        System.out.println("ID da peça a excluir: ");
                        String idPeca = sc.nextLine().trim();

                        estoqueService.excluirPeca(idPeca, usuarioLogado.getId());
                        System.out.println("Peça excluída!");
                    } catch (Exception e) {
                        System.out.println("Erro");
                    }
                } else if (opcaoEscolhidaProprietario == 6) {
                    try {
                        List<Agendamento> listaAgendamento = agendamentoService.listarTodos(usuarioLogado.getId());
                        if (listaAgendamento.isEmpty()) {
                            System.out.println("Nenhum agendamento.");
                        }
                        for (Agendamento agendamento : listaAgendamento) {
                            System.out.println("agendamento: " + agendamento.getId() + " | cliente: " + agendamento.getIdCliente()
                                    + " | " + agendamento.getData() + " " + agendamento.getHora()
                                    + " | " + agendamento.getStatus() + " | peças: " + agendamento.getIdsProdutos().size());
                        }
                    } catch (Exception e) {
                        System.out.println("Erro");
                    }
                } else if (opcaoEscolhidaProprietario == 0) {
                    return;
                } else {
                    System.out.println("Opcao invalida!");
                }

            } else {
                System.out.println("0- Deslogar");

                boolean ehFuncionario = usuarioLogado.getCargo().equalsIgnoreCase("funcionario");
                if (ehFuncionario) {
                    System.out.println("1- Ver peças");
                    System.out.println("2- Ver agendamentos");
                    System.out.println("3- Confirmar agendamento");
                    System.out.println("4- Cancelar agendamento");
                } else {
                    System.out.println("1- Ver peças disponíveis");
                    System.out.println("2- Agendar peças");
                    System.out.println("3- Meus agendamentos");
                }

                int opcaoEscolhidaFuncionario = sc.nextInt();
                sc.nextLine();

                if (ehFuncionario) {
                    if (opcaoEscolhidaFuncionario == 1) {
                        for (Produto produto : catalogoService.buscarPecas()) {
                            System.out.println(produto.getId() + " | " + produto.getNome() + " | " + produto.getDisponibilidade());
                        }
                        continue;
                    }
                    if (opcaoEscolhidaFuncionario == 2) {
                        try {
                            for (Agendamento agendamento : agendamentoService.listarTodos(usuarioLogado.getId())) {
                                System.out.println(agendamento.getId() + " | cliente: " + agendamento.getIdCliente()
                                        + " | " + agendamento.getData() + " " + agendamento.getHora() + " | " + agendamento.getStatus());
                            }
                        } catch (Exception e) {
                            System.out.println("Erro");
                        }
                        continue;
                    }
                    if (opcaoEscolhidaFuncionario == 3 || opcaoEscolhidaFuncionario == 4) {
                        try {
                            System.out.println("ID do agendamento: ");
                            String idAgendamento = sc.nextLine().trim();
                            if (opcaoEscolhidaFuncionario == 3) {
                                agendamentoService.confirmar(idAgendamento, usuarioLogado.getId());
                                System.out.println("Agendamento confirmado!");
                            } else {
                                agendamentoService.cancelar(idAgendamento, usuarioLogado.getId());
                                System.out.println("Agendamento cancelado!");
                            }
                        } catch (Exception e) {
                            System.out.println("Erro");
                        }
                        continue;
                    }
                } else {
                    if (opcaoEscolhidaFuncionario == 1) {
                        for (Produto produto : catalogoService.buscarPecas()) {
                            if (produto.getDisponibilidade() == Disponibilidade.DISPONIVEL) {
                                System.out.println(produto.getId() + " | " + produto.getNome() + " | " + produto.getCor()
                                        + " | tam " + produto.getTamanho() + " | R$ " + produto.getPreco());
                            }
                        }
                        continue;
                    }
                    if (opcaoEscolhidaFuncionario == 2) {
                        try {
                            System.out.println("IDs das peças (até 3, separados por vírgula): ");
                            List<String> idsProdutos = new ArrayList<>();
                            for (String parte : sc.nextLine().split(",")) {
                                idsProdutos.add(parte.trim());
                            }
                            System.out.println("Data (aaaa-mm-dd): ");
                            LocalDate data = LocalDate.parse(sc.nextLine().trim());
                            System.out.println("Hora (hh:mm): ");
                            LocalTime hora = LocalTime.parse(sc.nextLine().trim());

                            Agendamento ag = agendamentoService.agendar(usuarioLogado.getId(), idsProdutos, data, hora);
                            System.out.println("Agendamento criado! ID: " + ag.getId());
                        } catch (Exception e) {
                            System.out.println("Erro");
                        }
                        continue;
                    }
                    if (opcaoEscolhidaFuncionario == 3) {
                        try {
                            for (Agendamento agendamento : agendamentoService.listarDoCliente(usuarioLogado.getId())) {
                                System.out.println(agendamento.getId() + " | " + agendamento.getData() + " " + agendamento.getHora() + " | " + agendamento.getStatus());
                            }
                        } catch (Exception e) {
                            System.out.println("Erro");
                        }
                        continue;
                    }
                }

                if (opcaoEscolhidaFuncionario == 0) {
                    return;
                }
                System.out.println("Opcao invalida!");
            }
        }
    }
}