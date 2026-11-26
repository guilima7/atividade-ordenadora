package cliente;

import java.util.Arrays;

// Equivalente a Coordenadora da atividade 1, so que distribuindo o trabalho
// entre SERVIDORES em vez de threads locais.
//
// Fluxo:
// 1. particionarProporcional(): divide o vetor em pedacos proporcionais ao numero
//    de processadores de cada servidor.
// 2. ordenarRemotamente(): uma ThreadOrdenadoraRemota por servidor, start em todas, join em todas.
// 3. misturarRemotamente(): rodadas de ThreadMisturadoraRemota (merge feito nos servidores),
//    esperando cada rodada (join) antes da proxima, ate sobrar um vetor so.
public final class Distribuidora
{
    private Distribuidora () {}

    public static int[][] particionarProporcional (int[] vetor, ConversaComServidor[] servidores)
    {
        int quantidade = servidores.length;

        long totalProcessadores = 0;
        for (ConversaComServidor s : servidores)
            totalProcessadores += s.getProcessadores();

        // tamanho de cada pedaco = n * (processadores do servidor / total de processadores)
        // usa long para nao estourar int com vetores grandes
        int[] tamanhos = new int[quantidade];
        int distribuidos = 0;

        for (int i = 0; i < quantidade; i++)
        {
            tamanhos[i] = (int)((long)vetor.length * servidores[i].getProcessadores() / totalProcessadores);
            distribuidos += tamanhos[i];
        }

        // a divisao inteira arredonda para baixo; os elementos que sobraram
        // vao um para cada servidor, comecando pelo primeiro (mesma ideia do resto na atividade 1)
        int resto = vetor.length - distribuidos;
        for (int i = 0; resto > 0; i = (i + 1) % quantidade, resto--)
            tamanhos[i]++;

        int[][] pedacos = new int[quantidade][];
        int inicio = 0;

        for (int i = 0; i < quantidade; i++)
        {
            pedacos[i] = Arrays.copyOfRange(vetor, inicio, inicio + tamanhos[i]);
            inicio += tamanhos[i];

            System.out.println ("Servidor "+servidores[i]+" ("+servidores[i].getProcessadores()+
                                " processadores) recebera "+tamanhos[i]+" elementos");
        }

        return pedacos;
    }

    public static int[][] ordenarRemotamente (int[][] pedacos, ConversaComServidor[] servidores) throws Exception
    {
        ThreadOrdenadoraRemota[] ordenadoras = new ThreadOrdenadoraRemota[pedacos.length];

        // dispara todas ao mesmo tempo
        for (int i = 0; i < pedacos.length; i++)
        {
            ordenadoras[i] = new ThreadOrdenadoraRemota (servidores[i], pedacos[i]);
            ordenadoras[i].start();
        }

        // so pega o resultado DEPOIS do join
        for (int i = 0; i < pedacos.length; i++)
        {
            ordenadoras[i].join();

            if (!ordenadoras[i].deuCerto())
                throw new Exception ("Falha ao ordenar no servidor "+ordenadoras[i].getServidor());

            pedacos[i] = ordenadoras[i].getResultado();
        }

        return pedacos;
    }

    public static int[] misturarRemotamente (int[][] pedacos, ConversaComServidor[] servidores) throws Exception
    {
        int rodada = 1;

        while (pedacos.length > 1)
        {
            int pares = pedacos.length / 2;
            int sobra = pedacos.length % 2;

            System.out.println ("\nRodada "+rodada+" de mergeamento: "+pares+" par(es)");

            ThreadMisturadoraRemota[] misturadoras = new ThreadMisturadoraRemota[pares];
            int[][] proximos = new int[pares + sobra][];

            // O par i vai para o servidor i. Como pares <= servidores/2,
            // dois pares nunca usam a mesma conexao ao mesmo tempo.
            for (int i = 0; i < pares; i++)
            {
                misturadoras[i] = new ThreadMisturadoraRemota (servidores[i], pedacos[2*i], pedacos[2*i + 1]);
                misturadoras[i].start();
            }

            // espera a rodada inteira antes de comecar a proxima
            for (int i = 0; i < pares; i++)
            {
                misturadoras[i].join();

                if (!misturadoras[i].deuCerto())
                    throw new Exception ("Falha ao mergear no servidor "+misturadoras[i].getServidor());

                proximos[i] = misturadoras[i].getResultado();
            }

            // pedaco sem par passa direto para a proxima rodada
            if (sobra == 1)
                proximos[pares] = pedacos[pedacos.length - 1];

            pedacos = proximos;
            rodada++;
        }

        return pedacos[0];
    }
}
