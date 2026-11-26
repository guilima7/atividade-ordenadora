package servidor;

import comum.*;

import java.io.*;
import java.net.*;

public class SupervisoraDeConexao extends Thread
{
    private Parceiro usuario;
    private Socket   conexao;

    // guarda o vetor da ultima ordenacao/mergeamento ate o cliente pedir o resultado
    private int[] ultimoResultado = null;

    public SupervisoraDeConexao (Socket conexao) throws Exception
    {
        if (conexao==null)
            throw new Exception ("Conexao ausente");

        this.conexao = conexao;
    }

    public void run ()
    {
        ObjectOutputStream transmissor;
        try
        {
            transmissor =
            new ObjectOutputStream(
            this.conexao.getOutputStream());
        }
        catch (Exception erro)
        {
            return;
        }

        ObjectInputStream receptor=null;
        try
        {
            receptor=
            new ObjectInputStream(
            this.conexao.getInputStream());
        }
        catch (Exception err0)
        {
            try
            {
                transmissor.close();
            }
            catch (Exception falha)
            {} // so tentando fechar antes de acabar a thread

            return;
        }

        try
        {
            this.usuario =
            new Parceiro (this.conexao,
                          receptor,
                          transmissor);
        }
        catch (Exception erro)
        {} // sei que passei os parametros corretos

        try
        {
            for(;;)
            {
                Comunicado comunicado = this.usuario.envie ();

                if (comunicado==null)
                    return;

                else if (comunicado instanceof PedidoDeCapacidade)
                {
                    this.usuario.receba (new Capacidade (Runtime.getRuntime().availableProcessors()));
                }

                else if (comunicado instanceof PedidoDeOrdenacao)
                {
                    PedidoDeOrdenacao pedido = (PedidoDeOrdenacao)comunicado;
                    System.out.println ("Recebi um pedido de "+pedido);

                    // a mesma ordenacao PARALELA da atividade 1
                    this.ultimoResultado = Coordenadora.ordenarParalelamente (pedido.getVetor());

                    System.out.println ("Ordenacao pronta!");
                    this.usuario.receba (new OrdenacaoPronta ());
                }

                else if (comunicado instanceof PedidoDeMergeamento)
                {
                    PedidoDeMergeamento pedido = (PedidoDeMergeamento)comunicado;
                    System.out.println ("Recebi um pedido de "+pedido);

                    this.ultimoResultado = MergeSort.intercalar (pedido.getPrimeiro(), pedido.getSegundo());

                    System.out.println ("Mergeamento pronto!");
                    this.usuario.receba (new MergeamentoPronto ());
                }

                else if (comunicado instanceof PedidoDeResultado)
                {
                    System.out.println ("Enviando resultado ("+this.ultimoResultado.length+" elementos)");
                    this.usuario.receba (new Resultado (this.ultimoResultado));
                    this.ultimoResultado = null; // libera a memoria
                }

                else if (comunicado instanceof PedidoParaSair)
                {
                    this.usuario.adeus();
                    return;
                }
            }
        }
        catch (Exception erro)
        {
            try
            {
                transmissor.close ();
                receptor   .close ();
            }
            catch (Exception falha)
            {} // so tentando fechar antes de acabar a thread

            return;
        }
    }
}
