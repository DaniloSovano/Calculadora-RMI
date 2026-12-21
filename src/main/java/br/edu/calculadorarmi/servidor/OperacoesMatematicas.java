package br.edu.calculadorarmi.servidor;

import br.edu.calculadorarmi.comum.MetodoInfo;
import br.edu.calculadorarmi.comum.OperacaoInvalidaException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;

/** Catálogo e implementação das operações; a ordem de registro é a ordem do menu. */
public final class OperacoesMatematicas {
    private final Map<String, Operacao> operacoes = new LinkedHashMap<>();

    public OperacoesMatematicas() {
        registrar("1", "Soma", "Soma dois valores.", p -> p[0] + p[1], "Primeiro valor", "Segundo valor");
        registrar("2", "Subtração", "Subtrai o segundo valor do primeiro.", p -> p[0] - p[1], "Primeiro valor", "Segundo valor");
        registrar("3", "Multiplicação", "Multiplica dois valores.", p -> p[0] * p[1], "Primeiro valor", "Segundo valor");
        registrar("4", "Divisão", "Divide o primeiro valor pelo segundo.", p -> p[0] / p[1], "Dividendo", "Divisor");
        registrar("5", "Potenciação", "Eleva a base ao expoente.", p -> Math.pow(p[0], p[1]), "Base", "Expoente");
        registrar("6", "Raiz quadrada", "Calcula a raiz quadrada de um valor não negativo.", p -> Math.sqrt(p[0]), "Valor");
        registrar("7", "Porcentagem", "Calcula a porcentagem de um valor: valor × taxa / 100.", p -> p[0] * p[1] / 100, "Valor", "Taxa (%)");
        registrar("8", "Módulo", "Calcula o resto da divisão do primeiro valor pelo segundo.", p -> p[0] % p[1], "Dividendo", "Divisor");
        registrar("9", "Valor absoluto", "Obtém a distância até zero.", p -> Math.abs(p[0]), "Valor");
        registrar("10", "Fatorial", "Calcula n! para um inteiro de 0 a 170.", p -> fatorial((int) p[0]), "Inteiro (0 a 170)");
        registrar("11", "Máximo", "Obtém o maior entre dois valores.", p -> Math.max(p[0], p[1]), "Primeiro valor", "Segundo valor");
        registrar("12", "Mínimo", "Obtém o menor entre dois valores.", p -> Math.min(p[0], p[1]), "Primeiro valor", "Segundo valor");
    }

    private void registrar(String codigo, String nome, String descricao,
            ToDoubleFunction<double[]> calculo, String... parametros) {
        operacoes.put(codigo, new Operacao(new MetodoInfo(codigo, nome, descricao, parametros), calculo));
    }

    public MetodoInfo[] listar() {
        return operacoes.values().stream().map(o -> o.info).toArray(MetodoInfo[]::new);
    }

    public int quantidade() {
        return operacoes.size();
    }

    public double executar(String codigo, double[] parametros) throws OperacaoInvalidaException {
        Operacao operacao = operacoes.get(codigo);
        if (operacao == null) {
            throw new OperacaoInvalidaException("Código de método desconhecido: " + codigo);
        }
        if (parametros == null || parametros.length != operacao.info.getParametros().length) {
            throw new OperacaoInvalidaException("Quantidade de parâmetros inválida para " + operacao.info.getNome() + ".");
        }
        for (double parametro : parametros) {
            if (!Double.isFinite(parametro)) {
                throw new OperacaoInvalidaException("Os parâmetros devem ser números finitos.");
            }
        }
        if ((codigo.equals("4") || codigo.equals("8")) && parametros[1] == 0) {
            throw new OperacaoInvalidaException("Divisão por zero não é permitida.");
        }
        if (codigo.equals("6") && parametros[0] < 0) {
            throw new OperacaoInvalidaException("Raiz quadrada de número negativo não é real.");
        }
        if (codigo.equals("10") && (parametros[0] < 0 || parametros[0] > 170
                || parametros[0] != Math.rint(parametros[0]))) {
            throw new OperacaoInvalidaException("Fatorial exige um inteiro de 0 a 170.");
        }
        double resultado = operacao.calculo.applyAsDouble(parametros);
        if (!Double.isFinite(resultado)) {
            throw new OperacaoInvalidaException("O resultado não é um número real finito.");
        }
        return resultado;
    }

    private static double fatorial(int n) {
        double resultado = 1;
        for (int i = 2; i <= n; i++) resultado *= i;
        return resultado;
    }

    private static final class Operacao {
        private final MetodoInfo info;
        private final ToDoubleFunction<double[]> calculo;

        private Operacao(MetodoInfo info, ToDoubleFunction<double[]> calculo) {
            this.info = info;
            this.calculo = calculo;
        }
    }
}
