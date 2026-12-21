package br.edu.calculadorarmi.cliente;

import br.edu.calculadorarmi.comum.MetodoInfo;
import br.edu.calculadorarmi.comum.OperacaoInvalidaException;
import br.edu.calculadorarmi.comum.RepositorioRemoto;
import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/** Menu sem conhecimento prévio das operações oferecidas pelo servidor. */
public final class ClienteCalculadora {
    private final BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    private RepositorioRemoto repositorio;

    public static void main(String[] args) {
        if (args.length != 0 && args.length != 2) {
            System.err.println("Uso: ClienteCalculadora [ip porta-registry]");
            System.exit(2);
        }
        try {
            ClienteCalculadora cliente = new ClienteCalculadora();
            if (args.length == 2) cliente.conectar(args[0], args[1]);
            cliente.executarMenu();
        } catch (EOFException e) {
            System.out.println("\nEntrada encerrada. Até logo!");
        } catch (IOException e) {
            System.err.println("Erro de entrada: " + e.getMessage());
            System.exit(1);
        }
    }

    private void executarMenu() throws IOException {
        while (true) {
            if (repositorio == null) {
                System.out.println("\n=== Calculadora distribuída ===\n1 - Conectar a um servidor\n0 - Sair");
                String opcao = ler("Opção: ");
                if (opcao.equals("0")) break;
                if (opcao.equals("1")) conectar(ler("IP ou hostname: "), ler("Porta do Registry: "));
                else System.out.println("Opção inválida.");
                continue;
            }

            System.out.println("\n1 - Nome do repositório\n2 - Quantidade de métodos\n3 - Listar métodos"
                    + "\n4 - Executar método\n5 - Conectar a outro servidor\n0 - Sair");
            String opcao = ler("Opção: ");
            if (opcao.equals("0")) break;
            if (opcao.equals("5")) {
                repositorio = null;
                System.out.println("Escolha o próximo servidor.");
                continue;
            }
            try {
                switch (opcao) {
                    case "1": System.out.println("Repositório: " + repositorio.getNome()); break;
                    case "2": System.out.println("Métodos disponíveis: " + repositorio.getQuantidadeMetodos()); break;
                    case "3": listar(); break;
                    case "4": executarMetodo(); break;
                    default: System.out.println("Opção inválida.");
                }
            } catch (RemoteException e) {
                System.out.println("Comunicação com o servidor falhou: " + e.getMessage());
                repositorio = null;
                System.out.println("Você pode conectar-se novamente.");
            }
        }
        System.out.println("Cliente encerrado.");
    }

    private void conectar(String host, String textoPorta) {
        try {
            if (host.trim().isEmpty()) throw new IllegalArgumentException("IP ou hostname vazio.");
            int porta = Integer.parseInt(textoPorta.trim());
            if (porta < 1 || porta > 65535) throw new IllegalArgumentException("Porta fora do intervalo 1 a 65535.");
            Registry registry = LocateRegistry.getRegistry(host.trim(), porta);
            String[] nomes = registry.list(); // Força a conexão; getRegistry sozinho não se conecta.
            for (String nome : nomes) {
                Object remoto = registry.lookup(nome);
                if (remoto instanceof RepositorioRemoto) {
                    RepositorioRemoto candidato = (RepositorioRemoto) remoto;
                    System.out.println("Conectado ao repositório '" + candidato.getNome() + "' em " + host + ":" + porta + ".");
                    repositorio = candidato;
                    return;
                }
            }
            System.out.println("Nenhum repositório de calculadora encontrado nesse Registry.");
        } catch (NumberFormatException e) {
            System.out.println("Porta inválida: informe um número inteiro.");
        } catch (IllegalArgumentException e) {
            System.out.println("Endereço inválido: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Não foi possível conectar: " + e.getMessage());
        }
    }

    private void listar() throws RemoteException {
        for (MetodoInfo metodo : repositorio.listarMetodos()) {
            System.out.printf("%s - %s (%d parâmetro(s)): %s%n", metodo.getCodigo(),
                    metodo.getNome(), metodo.getParametros().length, metodo.getDescricao());
            String[] parametros = metodo.getParametros();
            for (int i = 0; i < parametros.length; i++) {
                System.out.printf("    %d. %s%n", i + 1, parametros[i]);
            }
        }
    }

    private void executarMetodo() throws IOException {
        MetodoInfo[] metodos = repositorio.listarMetodos();
        for (MetodoInfo metodo : metodos) {
            System.out.println(metodo.getCodigo() + " - " + metodo.getNome());
        }
        String codigo = ler("Código do método: ");
        MetodoInfo escolhido = null;
        for (MetodoInfo metodo : metodos) {
            if (metodo.getCodigo().equals(codigo)) {
                escolhido = metodo;
                break;
            }
        }
        if (escolhido == null) {
            System.out.println("Código desconhecido neste repositório.");
            return;
        }
        String[] nomes = escolhido.getParametros();
        double[] parametros = new double[nomes.length];
        for (int i = 0; i < nomes.length; i++) {
            String texto = ler(nomes[i] + ": ").replace(',', '.');
            try {
                parametros[i] = Double.parseDouble(texto);
                if (!Double.isFinite(parametros[i])) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                System.out.println("Número inválido. Operação cancelada.");
                return;
            }
        }
        try {
            System.out.println("Resultado: " + repositorio.executar(codigo, parametros));
        } catch (OperacaoInvalidaException e) {
            System.out.println("Operação inválida: " + e.getMessage());
        }
    }

    private String ler(String pergunta) throws IOException {
        System.out.print(pergunta);
        String linha = entrada.readLine();
        if (linha == null) throw new EOFException();
        return linha.trim();
    }
}
