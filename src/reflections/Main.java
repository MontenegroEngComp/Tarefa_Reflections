package reflections;

public class Main {

    public static void main(String[] args) {
        imprimir(Cliente.class);
        imprimir(Produto.class);
        imprimir(Endereco.class);

        System.out.println();
        imprimirConsulta(Cliente.class);
        imprimirConsulta(Produto.class);
    }

    // O nome da tabela não aparece aqui: ele vem da anotação de cada classe.
    private static void imprimir(Class<?> classe) {
        try {
            System.out.println(classe.getSimpleName() + " -> " + LeitorDeTabela.lerNome(classe));
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void imprimirConsulta(Class<?> classe) {
        try {
            System.out.println(MontadorDeConsulta.montarSelect(classe));
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
