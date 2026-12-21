package br.edu.calculadorarmi.comum;

import java.rmi.Remote;
import java.rmi.RemoteException;

/** Contrato compartilhado entre processos cliente e servidor. */
public interface RepositorioRemoto extends Remote {
    String getNome() throws RemoteException;
    int getQuantidadeMetodos() throws RemoteException;
    MetodoInfo[] listarMetodos() throws RemoteException;
    double executar(String codigo, double[] parametros)
            throws RemoteException, OperacaoInvalidaException;

    double soma(double a, double b) throws RemoteException, OperacaoInvalidaException;
    double subtracao(double a, double b) throws RemoteException, OperacaoInvalidaException;
    double multiplicacao(double a, double b) throws RemoteException, OperacaoInvalidaException;
    double divisao(double dividendo, double divisor) throws RemoteException, OperacaoInvalidaException;
    double potenciacao(double base, double expoente) throws RemoteException, OperacaoInvalidaException;
    double raizQuadrada(double valor) throws RemoteException, OperacaoInvalidaException;
    double porcentagem(double valor, double taxa) throws RemoteException, OperacaoInvalidaException;
    double modulo(double dividendo, double divisor) throws RemoteException, OperacaoInvalidaException;
    double valorAbsoluto(double valor) throws RemoteException, OperacaoInvalidaException;
    double fatorial(double valor) throws RemoteException, OperacaoInvalidaException;
    double maximo(double a, double b) throws RemoteException, OperacaoInvalidaException;
    double minimo(double a, double b) throws RemoteException, OperacaoInvalidaException;
}
