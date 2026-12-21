package br.edu.calculadorarmi.servidor;

import br.edu.calculadorarmi.comum.RepositorioRemoto;
import java.net.InetAddress;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

/** Um processo, um Registry e um repositório identificável. */
public final class ServidorCalculadora {
    private ServidorCalculadora() { }

    public static void main(String[] args) {
        if (args.length != 3 && args.length != 4) {
            System.err.println("Uso: ServidorCalculadora <nome> <ip-anunciado> <porta-registry> [porta-objeto]");
            System.exit(2);
        }
        try {
            String nome = args[0].trim();
            if (nome.isEmpty()) throw new IllegalArgumentException("Nome vazio.");
            InetAddress endereco = InetAddress.getByName(args[1]);
            if (endereco.isAnyLocalAddress()) {
                throw new IllegalArgumentException("Informe um IP alcançável, não o endereço curinga.");
            }
            String ip = endereco.getHostAddress();
            int portaRegistry = porta(args[2]);
            int portaObjeto = args.length == 4 ? porta(args[3]) : portaRegistry + 1;
            if (portaObjeto > 65535 || portaRegistry == portaObjeto) {
                throw new IllegalArgumentException("As portas do Registry e do objeto devem ser diferentes e válidas.");
            }

            // Deve ser definido antes de exportar o objeto para que o stub anuncie o IP correto.
            System.setProperty("java.rmi.server.hostname", ip);
            RepositorioImpl implementacao = new RepositorioImpl(nome);
            RepositorioRemoto stub = (RepositorioRemoto) UnicastRemoteObject.exportObject(implementacao, portaObjeto);
            Registry registry = LocateRegistry.createRegistry(portaRegistry);
            registry.rebind(nome, stub);
            System.out.printf("Servidor '%s' pronto em %s: Registry=%d, objeto=%d, métodos=%d%n",
                    nome, ip, portaRegistry, portaObjeto, implementacao.getQuantidadeMetodos());
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    registry.unbind(nome);
                    UnicastRemoteObject.unexportObject(implementacao, true);
                    UnicastRemoteObject.unexportObject(registry, true);
                } catch (Exception ignored) {
                    // O encerramento do processo também libera as portas.
                }
            }));
        } catch (Exception e) {
            System.err.println("Erro ao iniciar servidor: " + e.getMessage());
            System.exit(1);
        }
    }

    private static int porta(String texto) {
        int valor = Integer.parseInt(texto);
        if (valor < 1 || valor > 65535) throw new IllegalArgumentException("Porta fora do intervalo 1 a 65535.");
        return valor;
    }
}
