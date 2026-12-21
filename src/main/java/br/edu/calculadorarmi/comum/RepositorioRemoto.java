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
}
