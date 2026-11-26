package cliente;

// Programa CLIENTE.
// Uso: java -cp out cliente.Cliente IP:PORTA [IP:PORTA ...]
// Ex.: java -cp out cliente.Cliente 192.168.0.10:3001 192.168.0.11:3001 192.168.0.12:3001
public class Cliente
{
    public static void main (String[] args)
    {
        if (args.length < 1)
        {
            System.err.println ("Uso esperado: java -cp out cliente.Cliente IP:PORTA [IP:PORTA ...]");
            System.err.println ("Exemplo:      java -cp out cliente.Cliente 192.168.0.10:3001 192.168.0.11:3001\n");
            return;
        }

        // le os IPs e portas dos servidores (vetor args da main, como pede o enunciado)
        String[] hosts  = new String[args.length];
        int[]    portas = new int[args.length];
        try
        {
            for (int i = 0; i < args.length; i++)
            {
                String[] hostEPorta = args[i].split(":");
                hosts [i] = hostEPorta[0];
                portas[i] = Integer.parseInt(hostEPorta[1]);
            }
        }
        catch (Exception erro)
        {
            System.err.println ("Indique os servidores como IP:PORTA!\n");
            return;
        }

        while (true)
        {
            // parte MOVIDA da atividade 1: tamanho do vetor + digitar/popular aleatoriamente
            int[] vetorEntrada = Console.telaInicial();

            ConversaComServidor[] servidores = new ConversaComServidor[args.length];

            try
            {
                // conecta em todos os servidores e descobre a capacidade de cada um
                for (int i = 0; i < servidores.length; i++)
                {
                    servidores[i] = new ConversaComServidor (hosts[i], portas[i]);
                    System.out.println ("Conectando em "+servidores[i]+"...");
                    servidores[i].conectar();
                }

                System.out.println ("\nIniciando ordenacao distribuida...");
                long inicio = System.nanoTime();

                int[][] pedacos = Distribuidora.particionarProporcional (vetorEntrada, servidores);

                pedacos = Distribuidora.ordenarRemotamente (pedacos, servidores);

                int[] resultado = Distribuidora.misturarRemotamente (pedacos, servidores);

                long fim = System.nanoTime();

                double tempoMs = (fim - inicio) / 1_000_000.0;

                System.out.println ("\nOrdenacao distribuida concluida!");

                // avisa os servidores que acabamos ANTES de mostrar o menu,
                // para que fiquem livres para o proximo cliente
                for (ConversaComServidor s : servidores)
                    s.encerrar();

                Console.telaDeResultado (vetorEntrada, resultado, tempoMs);
            }
            catch (Exception erro)
            {
                System.err.println ("\nErro: "+erro.getMessage());
                System.err.println ("Verifique se todos os servidores estao ativos e livres.\n");
            }
            finally
            {
                // em caso de erro no meio do caminho, garante que ninguem fica preso
                for (ConversaComServidor s : servidores)
                    if (s != null) s.encerrar();
            }
        }
    }
}
