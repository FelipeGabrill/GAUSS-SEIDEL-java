package algoritmo;

import java.util.Scanner;

public class GaussSeidel {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int n;
        
        try {
            n = lerNumeroIncognitas(sc);
        } catch (Exception e) {
            System.out.println("Erro ao ler número de incógnitas.");
            sc.close();
            return; 
        }
        
        double[][] A = new double[n][n];
        double[] b = new double[n];
        double[] x = new double[n];
       
        try {
        	lerMatriz(A, sc, n);
            lerVetorB(b, sc, n);
            lerSolucaoInicial(x, sc, n);
        } catch(Exception e) {
        	System.out.println("Erro de input. Encerrando programa.");
            sc.close();
            return;         
        }

        double tolerancia = lerTolerancia(sc);

        System.out.println("\n=================================\n");

        if (criterioSassenfeld(A, n) || criterioLinhas(A, n)) {
            System.out.println("\n O método converge pelo critério de Sassenfeld e criterio linha.\n");
            gaussSeidel(A, b, x, n, tolerancia);
        } else {
            System.out.println("\n O método pode NÃO convergir (Sassenfeld ou criterio linha falhou).");
        }

        sc.close();
    }

    // ==============================
    // ENTRADAS
    // ==============================

    private static int lerNumeroIncognitas(Scanner sc) {
        System.out.println("=================================");
        System.out.print("Digite o número de incógnitas: ");
        return sc.nextInt();
    }

    private static void lerMatriz(double[][] A, Scanner sc, int n) {
        System.out.println("\n=================================");
        System.out.println("Entrada da matriz A");
        System.out.println("=================================\n");

        for (int i = 0; i < n; i++) {
            System.out.println("---- Linha " + (i + 1) + " ----");
            for (int j = 0; j < n; j++) {
                System.out.print("A[" + i + "][" + j + "] = ");
                A[i][j] = sc.nextDouble();
            }
            System.out.println();
        }
    }

    private static void lerVetorB(double[] b, Scanner sc, int n) {
        System.out.println("\n=================================");
        System.out.println("Entrada do vetor b");
        System.out.println("=================================\n");

        for (int i = 0; i < n; i++) {
            System.out.print("b[" + i + "] = ");
            b[i] = sc.nextDouble();
        }
        System.out.println();
    }

    private static void lerSolucaoInicial(double[] x, Scanner sc, int n) {
        System.out.println("\n=================================");
        System.out.println("Solução inicial");
        System.out.println("=================================\n");

        for (int i = 0; i < n; i++) {
            System.out.print("x[" + i + "] = ");
            x[i] = sc.nextDouble();
        }
        System.out.println();
    }

    private static double lerTolerancia(Scanner sc) {
        System.out.println("\n=================================");
        System.out.println("Configuração");
        System.out.println("=================================\n");

        System.out.print("Digite a tolerância: ");
        return sc.nextDouble();
    }
    
 // ==============================
 // CRITÉRIO DAS LINHAS (DOMINÂNCIA DIAGONAL)
 // ==============================
 public static boolean criterioLinhas(double[][] A, int n) {

     boolean estritamenteDominante = false;

     System.out.println("\nVerificação por dominância diagonal:");

     for (int i = 0; i < n; i++) {

         double soma = 0;

         for (int j = 0; j < n; j++) {
             if (j != i) {
                 soma += Math.abs(A[i][j]);
             }
         }

         double diagonal = Math.abs(A[i][i]);

         System.out.printf(
             "Linha %d: |a_ii| = %.6f | soma = %.6f -> ",
             i, diagonal, soma
         );

         if (diagonal < soma) {
             System.out.println(" NÃO dominante");
             return false; 
         } else if (diagonal > soma) {
             System.out.println(" Estritamente dominante");
             estritamenteDominante = true;
         } else {
             System.out.println("✔ Dominante");
         }
     }

     return estritamenteDominante;
 }

    // ==============================
    // SASSENFELD
    // ==============================

    public static boolean criterioSassenfeld(double[][] A, int n) {

        double[] beta = new double[n];

        for (int i = 0; i < n; i++) {

            double soma = 0;

            for (int j = 0; j < n; j++) {
                if (j != i) {
                    soma += (j < i)
                            ? Math.abs(A[i][j]) * beta[j]
                            : Math.abs(A[i][j]);
                }
            }

            beta[i] = soma / Math.abs(A[i][i]);
        }

        double max = beta[0];
        for (int i = 1; i < n; i++) {
            max = Math.max(max, beta[i]);
        }

        System.out.println("\nBetas de Sassenfeld:");
        for (int i = 0; i < n; i++) {
            System.out.printf("β%d = %.6f\n", i, beta[i]);
        }

        System.out.println("Máximo β = " + max);

        return max < 1;
    }

    // ==============================
    // GAUSS-SEIDEL
    // ==============================

    public static void gaussSeidel(double[][] A, double[] b, double[] x, int n, double tolerancia) {

        double erro;
        int iter = 0;

        do {
            erro = 0;

            System.out.println("Iteração " + (iter + 1));

            for (int i = 0; i < n; i++) {

                double antigo = x[i];
                double soma = b[i];

                for (int j = 0; j < n; j++) {
                    if (j != i) {
                        soma -= A[i][j] * x[j];
                    }
                }

                x[i] = soma / A[i][i];

                erro = Math.max(erro, Math.abs(x[i] - antigo));

                System.out.printf("x%d = %.6f\n", i, x[i]);
            }

            System.out.println();
            iter++;

        } while (erro > tolerancia);

        System.out.println("Convergiu em " + iter + " iterações.");
    }
}