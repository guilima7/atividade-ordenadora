package comum;

import java.io.*;

public class Comunicado implements Serializable, Cloneable
{
    // UID fixo: garante que notebooks com JDKs diferentes conseguem
    // desserializar as mensagens uns dos outros
    private static final long serialVersionUID = 1L;
}
