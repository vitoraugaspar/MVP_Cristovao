package repository.Imp;

import entity.Usuario;
import enums.Cargo;
import repository.IUsuarioRepository;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class UsuarioRepository implements IUsuarioRepository {

    private Path caminhoArquivo = Paths.get("dados", "usuarios.txt");

    @Override
    public void cadastrar(Usuario usuario) {
        String linhaUsuario = usuario.toLine() + System.lineSeparator();
        try {
            Files.createDirectories(caminhoArquivo.getParent());
            Files.writeString(
                    caminhoArquivo,
                    linhaUsuario,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException excecao) {
            System.out.println("Erro ao salvar: " + excecao.getMessage());
        }
    }

    @Override
    public Usuario buscarPorId(String idProcurado) {
        if (!Files.exists(caminhoArquivo)) {
            return null;
        }
        try (BufferedReader leitorArquivo = new BufferedReader(new FileReader(caminhoArquivo.toFile()))) {
            String linha;
            while ((linha = leitorArquivo.readLine()) != null) {
                String[] campos = linha.split(";");
                if (campos.length < 4) continue;

                if (campos[0].equalsIgnoreCase(idProcurado)) {
                    Cargo cargoUsuario = Usuario.parseCargo(campos[3]);
                    return Usuario.criarPorCargo(campos[0], campos[1], campos[2], cargoUsuario);
                }
            }
        } catch (IOException excecao) {
            System.out.println("Erro ao ler: " + excecao.getMessage());
        }
        return null;
    }

    @Override
    public Usuario buscarPorNome(String nomeProcurado) {
        if (!Files.exists(caminhoArquivo)) {
            return null;
        }
        try (BufferedReader leitorArquivo = new BufferedReader(new FileReader(caminhoArquivo.toFile()))) {
            String linha;
            while ((linha = leitorArquivo.readLine()) != null) {
                String[] campos = linha.split(";");
                if (campos.length < 4) continue;

                if (campos[1].trim().equalsIgnoreCase(nomeProcurado)) {
                    Cargo cargoUsuario = Usuario.parseCargo(campos[3]);
                    return Usuario.criarPorCargo(campos[0], campos[1], campos[2], cargoUsuario);
                }
            }
        } catch (IOException excecao) {
            System.out.println("Erro ao ler: " + excecao.getMessage());
        }
        return null;
    }

    @Override
    public boolean excluirFuncionario(String nomeProcurado) {
        if (!Files.exists(caminhoArquivo)) {
            return false;
        }
        try {
            List<String> linhasArquivo = Files.readAllLines(caminhoArquivo);
            List<String> linhasMantidas = new ArrayList<>();
            boolean colaboradorRemovido = false;

            for (String linha : linhasArquivo) {
                String[] campos = linha.split(";");
                if (campos.length < 4) continue;

                Cargo cargoLinha = Usuario.parseCargo(campos[3]);
                boolean colaboradorExcluido = campos[1].equalsIgnoreCase(nomeProcurado)
                        && cargoLinha == Cargo.COLABORADOR;

                if (colaboradorExcluido) {
                    colaboradorRemovido = true;
                } else {
                    linhasMantidas.add(linha);
                }
            }
            Files.write(caminhoArquivo, linhasMantidas);
            return colaboradorRemovido;
        } catch (IOException excecao) {
            System.out.println("Erro ao excluir: " + excecao.getMessage());
            return false;
        }
    }
}