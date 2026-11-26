package cliente;

// Mesma ideia da ThreadMisturadora da atividade 1, mas o merge e feito por um SERVIDOR.
public class ThreadMisturadoraRemota extends Thread
{
    private final ConversaComServidor servidor;
    private final int[] primeiro;
    private final int[] segundo;
    private int[] resultado;
    private Exception erro;

    public ThreadMisturadoraRemota (ConversaComServidor servidor, int[] primeiro, int[] segundo)
    {
        this.servidor = servidor;
        this.primeiro = primeiro;
        this.segundo  = segundo;
    }

    @Override
    public void run ()
    {
        try
        {
            System.out.println ("Pedindo para "+servidor+" mergear "+primeiro.length+" + "+segundo.length+" elementos...");
            resultado = servidor.mergear (primeiro, segundo);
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
