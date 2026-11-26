package comum;

// SERVIDOR -> CLIENTE: o resultado em si de uma ordenacao/mergeamento (o vetor resultante)
public class Resultado extends Comunicado
{
    private static final long serialVersionUID = 1L;

    private int[] vetor;

    public Resultado (int[] vetor) throws Exception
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
        return ("resultado com "+this.vetor.length+" elementos");
    }
}
