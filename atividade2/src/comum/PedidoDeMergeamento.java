package comum;

// CLIENTE -> SERVIDOR: "intercale (merge) estes dois vetores ja ordenados"
public class PedidoDeMergeamento extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private int[] primeiro;
    private int[] segundo;

    public PedidoDeMergeamento (int[] primeiro, int[] segundo) throws Exception
    {
        if (primeiro==null || segundo==null)
            throw new Exception ("Vetor ausente");

        this.primeiro = primeiro;
        this.segundo  = segundo;
    }

    public int[] getPrimeiro ()
    {
        return this.primeiro;
    }

    public int[] getSegundo ()
    {
        return this.segundo;
    }

    public String toString ()
    {
        return ("mergeamento de "+this.primeiro.length+" + "+this.segundo.length+" elementos");
    }
}
