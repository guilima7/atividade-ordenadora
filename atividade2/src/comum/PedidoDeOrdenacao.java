package comum;

// CLIENTE -> SERVIDOR: "ordene este pedaco do vetor"
public class PedidoDeOrdenacao extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private int[] vetor;

    public PedidoDeOrdenacao (int[] vetor) throws Exception
    {
        if (vetor==null)
            throw new Exception ("Vetor ausente");

        this.vetor = vetor;
    }

    public int[] getVetor ()
    {
        return this.vetor;
    }

    public String toString ()
    {
        return ("ordenacao de "+this.vetor.length+" elementos");
    }
}
