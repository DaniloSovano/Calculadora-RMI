package br.edu.calculadorarmi.comum;

/** Erro de entrada ou de domínio matemático devolvido pelo servidor. */
public class OperacaoInvalidaException extends Exception {
    private static final long serialVersionUID = 1L;

    public OperacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
