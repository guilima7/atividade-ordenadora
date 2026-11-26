package cliente;

import comum.Teclado;

import java.util.Arrays;

// Classe com métodos estáticos para exibição de interface (MOVIDA da atividade 1 para o CLIENTE)
public final class Console{

    private Console() {}

    // Metodo que imprime a tela inicial do programa
    // Ele retorna o vetor de entrada inputado pelo usuario
    public static int[] telaInicial(){

        System.out.println("""
        ========================================================
                  ORDENAÇÃO DISTRIBUÍDA DE VETORES
        ========================================================
                      PUC-Campinas
                  Engenharia de Software

          Merge Sort paralelo distribuído entre servidores
        --------------------------------------------------------
          1. Defina o tamanho e os valores do vetor.
          2. Os pedaços são enviados aos SERVIDORES.
          3. Consulte o resultado e o tempo de execução.
        ========================================================
        """);

        System.out.println("Insira o tamanho do vetor a ser ordenado:");

        // O vetor devera ter, no minimo, um elemento.
        int tamanho = Teclado.lerInteiro(1, Integer.MAX_VALUE);

        System.out.println("Como deseja gerar os valores do vetor?");
        System.out.println("""
                [1] - Gerar manualmente
                [2] - Gerar aleatoriamente
                """);

        int opcao = Teclado.lerInteiro(1,2);

        return switch (opcao) {
            case 1 -> GeradorVetor.gerarManual(tamanho);
            case 2 -> GeradorVetor.gerarAleatorio(tamanho);
            default -> throw new IllegalStateException(
                    "Uma opção inesperada foi recebida:" + opcao
            );
        };
    }

    public static void telaDeResultado(
            int[] vetorOriginal,
            int[] vetorOrdenado,
            double tempoExecucaoMs
    ) {

        System.out.println(estaOrdenado(vetorOrdenado) && vetorOrdenado.length == vetorOriginal.length
                ? "Vetor ordenado com sucesso! (conferido)"
                : "ATENÇÃO: o vetor recebido NÃO está corretamente ordenado!");

        while(true){

            System.out.println("Selecione a opção:");
            System.out.println("""
                [1] - Exibir vetor original
                [2] - Exibir vetor ordenado
                [3] - Exibir trecho do vetor ordenado
                [4] - Exibir tempo de execução
                [5] - Reiniciar novo vetor

                [6] - Sair
                """);

            int opcao = Teclado.lerInteiro(1, 6);

            switch (opcao) {
                case 1 -> imprimirVetor(vetorOriginal);
                case 2 -> imprimirVetor(vetorOrdenado);
                case 3 -> imprimirTrecho(vetorOrdenado);
                case 4 -> imprimirTempoDeExecucao(tempoExecucaoMs);
                case 5 -> { return; }
                case 6 -> System.exit(0);
            }
        }
    }

    private static boolean estaOrdenado(int[] vetor){
        for (int i = 1; i < vetor.length; i++)
            if (vetor[i - 1] > vetor[i])
                return false;
        return true;
    }

    private static void imprimirVetor(int[] vetor){

        System.out.println("""
            //
            // EXIBIÇÃO DO VETOR
            //
            """);

        System.out.println("Tamanho do vetor: " + vetor.length);

        System.out.println("""
            [1] - Exibir vetor completo
            [2] - Exibir os primeiros 100 elementos
            """);

        int opcao = Teclado.lerInteiro(1, 2);

        switch (opcao) {
            case 1 -> System.out.println(Arrays.toString(vetor));
            case 2 -> {
                int limite = Math.min(100, vetor.length);
                System.out.println(Arrays.toString(Arrays.copyOfRange(vetor, 0, limite)));
            }
        }

        Teclado.aguardarTecla();
    }

    private static void imprimirTrecho(int[] vetor){

        int de  = Teclado.lerInteiro("Posição inicial (0 a " + (vetor.length - 1) + "):", 0, vetor.length - 1);
        int ate = Teclado.lerInteiro("Posição final (" + de + " a " + (vetor.length - 1) + "):", de, vetor.length - 1);

        for (int i = de; i <= ate; i++)
            System.out.println("[" + i + "] = " + vetor[i]);

        Teclado.aguardarTecla();
    }

    private static void imprimirTempoDeExecucao(double tempoExecucaoMs){

        System.out.println("""
                //
                // PERFORMANCE DE EXECUÇÃO
                //
                """);

        System.out.printf("Tempo da ordenação distribuída: %.3f ms%n", tempoExecucaoMs);
        System.out.println("(inclui envio pela rede, ordenação nos servidores e mergeamentos)");

        Teclado.aguardarTecla();
    }
}
