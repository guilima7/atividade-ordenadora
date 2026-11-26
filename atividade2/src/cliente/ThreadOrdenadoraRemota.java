package cliente;

// Mesma ideia da ThreadOrdenadora da atividade 1, mas em vez de ordenar aqui,
// manda o pedaco para um SERVIDOR ordenar. Uma thread por servidor, todas ao mesmo tempo.
public class ThreadOrdenadoraRemota extends Thread
{
    private final ConversaComServidor servidor;
    private final int[] pedaco;
    private int[] resultado;
    private Exception erro;

    public ThreadOrdenadoraRemota (ConversaComServidor servidor, int[] pedaco)
    {
        this.servidor = servidor;
        this.pedaco   = pedaco;
    }

    @Override
    public void run ()
    {
        try
        {
            System.out.println ("Enviando "+pedaco.length+" elementos para "+servidor+" ordenar...");
            resultado = servidor.ordenar (pedaco);
            System.out.println ("Pedaco ordenado recebido de "+servidor);
        }
        catch (Exception e)
        {
            erro = e;
        }
    }

    public boolean deuCerto ()
    {
        return erro==null && resultado!=null;
    }

    public int[] getResultado ()
    {
        return resultado;
    }

    public ConversaComServidor getServidor ()
    {
        return servidor;
    }
}
