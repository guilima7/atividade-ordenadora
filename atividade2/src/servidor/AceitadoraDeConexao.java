package servidor;

import java.net.*;

public class AceitadoraDeConexao extends Thread
{
    private ServerSocket pedido;

    public AceitadoraDeConexao (String porta) throws Exception
    {
        if (porta==null)
            throw new Exception ("Porta ausente");

        try
        {
            this.pedido =
            new ServerSocket (Integer.parseInt(porta));
        }
        catch (Exception  erro)
        {
            throw new Exception ("Porta invalida");
        }
    }

    public void run ()
    {
        for(;;)
        {
            Socket conexao=null;
            try
            {
                conexao = this.pedido.accept();
            }
            catch (Exception erro)
            {
                continue;
            }

            System.out.println ("Cliente conectado: "+conexao.getInetAddress().getHostAddress());

            SupervisoraDeConexao supervisoraDeConexao=null;
            try
            {
                supervisoraDeConexao =
                new SupervisoraDeConexao (conexao);
            }
            catch (Exception erro)
            {} // sei que passei parametros corretos para o construtor

            supervisoraDeConexao.start();

            // DIFERENCA para o modelo do professor: aqui esperamos a supervisora
            // terminar (join) ANTES de aceitar outro cliente. Assim o servidor
            // atende apenas UM cliente por vez; o proximo fica na fila do accept.
            try
            {
                supervisoraDeConexao.join();
            }
            catch (InterruptedException erro)
            {}

            System.out.println ("Cliente encerrou o uso do servidor. Aguardando proximo cliente...\n");
        }
    }
}
