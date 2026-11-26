package servidor;

import comum.Teclado;

// Programa SERVIDOR: o que sobrou da atividade 1 (a ordenacao paralela),
// agora atendendo pedidos que chegam pela rede.
//
// Uso: java -cp out servidor.Servidor [PORTA]
public class Servidor
{
    public static String PORTA_PADRAO = "3001";

    public static void main (String[] args)
    {
        if (args.length>1)
        {
            System.err.println ("Uso esperado: java -cp out servidor.Servidor [PORTA]\n");
            return;
        }

        String porta=Servidor.PORTA_PADRAO;

        if (args.length==1)
            porta = args[0];

        // 1) a main inicia a thread AceitadoraDeConexao...
        AceitadoraDeConexao aceitadoraDeConexao=null;
        try
        {
            aceitadoraDeConexao = new AceitadoraDeConexao (porta);
            aceitadoraDeConexao.setDaemon (true); // nao segura a JVM aberta depois do DESATIVAR
            aceitadoraDeConexao.start();
        }
        catch (Exception erro)
        {
            System.err.println ("Escolha uma porta apropriada e liberada para uso!\n");
            return;
        }

        System.out.println ("Servidor ativo na porta "+porta+"!");
        System.out.println ("Processadores nesta maquina: "+Runtime.getRuntime().availableProcessors());
        System.out.println ("Digite DESATIVAR para encerrar o servidor.\n");

        // 2) ...e entao passa a esperar a digitacao do comando DESATIVAR
        for(;;)
        {
            String comando = Teclado.lerLinha().trim();

            if (comando.equalsIgnoreCase ("DESATIVAR"))
                break;

            System.out.println ("Comando invalido! Digite DESATIVAR para encerrar.");
        }

        System.out.println ("Servidor desativado.");
        System.exit (0);
    }
}
