package cliente;

import comum.*;

import java.io.*;
import java.net.*;

// Representa a conexao do CLIENTE com UM servidor.
// A conexao fica aberta durante toda a ordenacao (ordenar pedaco + mergear),
// e so e encerrada com PedidoParaSair no final.
public class ConversaComServidor
{
    private String   host;
    private int      porta;
    private Parceiro servidor;
    private int      processadores;

    public ConversaComServidor (String host, int porta) throws Exception
    {
        if (host==null)
            throw new Exception ("Host ausente");

        this.host  = host;
        this.porta = porta;
    }

    // Abre o socket e ja pergunta quantos processadores o servidor tem
    public void conectar () throws Exception
    {
        Socket conexao = new Socket (this.host, this.porta);

        ObjectOutputStream transmissor =
        new ObjectOutputStream (conexao.getOutputStream());

        ObjectInputStream receptor =
        new ObjectInputStream (conexao.getInputStream());

        this.servidor = new Parceiro (conexao, receptor, transmissor);

        this.servidor.receba (new PedidoDeCapacidade ());
        Comunicado resposta = this.servidor.envie ();

        if (!(resposta instanceof Capacidade))
            throw new Exception ("Resposta inesperada do servidor "+this);

        this.processadores = ((Capacidade)resposta).getProcessadores();
    }

    // PedidoDeOrdenacao -> espera OrdenacaoPronta -> PedidoDeResultado -> Resultado
    public int[] ordenar (int[] pedaco) throws Exception
    {
        this.servidor.receba (new PedidoDeOrdenacao (pedaco));

        if (!(this.servidor.envie () instanceof OrdenacaoPronta))
            throw new Exception ("Esperava OrdenacaoPronta de "+this);

        return this.pedirResultado ();
    }

    // PedidoDeMergeamento -> espera MergeamentoPronto -> PedidoDeResultado -> Resultado
    public int[] mergear (int[] primeiro, int[] segundo) throws Exception
    {
        this.servidor.receba (new PedidoDeMergeamento (primeiro, segundo));

        if (!(this.servidor.envie () instanceof MergeamentoPronto))
            throw new Exception ("Esperava MergeamentoPronto de "+this);

        return this.pedirResultado ();
    }

    private int[] pedirResultado () throws Exception
    {
        this.servidor.receba (new PedidoDeResultado ());
        Comunicado resposta = this.servidor.envie ();

        if (!(resposta instanceof Resultado))
            throw new Exception ("Esperava Resultado de "+this);

        return ((Resultado)resposta).getVetor();
    }

    // Avisa o servidor que terminamos; assim ele libera para o proximo cliente
    public void encerrar ()
    {
        if (this.servidor==null) return;

        try
        {
            this.servidor.receba (new PedidoParaSair ());
            this.servidor.adeus  ();
        }
        catch (Exception erro)
        {} // so tentando encerrar

        this.servidor = null; // chamar de novo nao faz nada
    }

    public int getProcessadores ()
    {
        return this.processadores;
    }

    public String toString ()
    {
        return this.host+":"+this.porta;
    }
}
