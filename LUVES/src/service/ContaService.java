package service;

import entity.Usuario;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class ContaService {
    private Path caminho = Paths.get("usuarios.txt");

    public void cadastrar(Usuario usuarioLogado) {
        String linha = usuarioLogado.toLine() + System.lineSeparator();

        try {
            Files.writeString(
                    caminho,
                    linha,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
    }

    public Usuario buscarPorNome(String nomeProcurado){

        if(!Files.exists(caminho)){
            return null;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(caminho.toFile()))) {

            String line;
            while((line = br.readLine()) != null) {

                String[] partes = line.split(";");

                if (partes.length < 4) {
                    continue;
                }

                if (partes[1].equalsIgnoreCase(nomeProcurado)) {
                    return new Usuario(partes[0], partes[1], partes[2], partes[3]);
                }
            }
        }catch (IOException e){
            System.out.println("Erro ao ler: " + e.getMessage());

        }
        return null;
    }

    public boolean excluirFuncionario(String nomeProcurado) {

        if (!Files.exists(caminho)) {
            return false;
        }

        try {
            List<String> linhas = Files.readAllLines(caminho);
            List<String> mantidas = new ArrayList<>();
            boolean removeu = false;

            for (String linha : linhas) {
                String[] partes = linha.split(";");

                if (partes.length < 4) {
                    continue;
                }

                boolean funcionarioExcluido = partes[1].equalsIgnoreCase(nomeProcurado) && partes[3].equals("funcionario");

                if (funcionarioExcluido) {
                    removeu = true;
                } else {
                    mantidas.add(linha);
                }
            }

            Files.write(caminho, mantidas);

            return removeu;

        } catch (IOException e) {
            System.out.println("Erro ao excluir");
            return false;
        }
    }
}
