package reflections;

public class LeitorDeTabela {

    // Class<?> aceita qualquer classe: o leitor não precisa conhecer Cliente nem Produto.
    public static String lerNome(Class<?> classe) {
        if (!classe.isAnnotationPresent(Tabela.class)) {
            throw new IllegalArgumentException(
                    "A classe " + classe.getSimpleName() + " não tem a anotação @Tabela");
        }

        Tabela tabela = classe.getAnnotation(Tabela.class);

        // O compilador obriga a informar um texto, mas aceita um texto vazio.
        if (tabela.value().isBlank()) {
            throw new IllegalArgumentException(
                    "A classe " + classe.getSimpleName() + " tem a anotação @Tabela, mas sem o nome da tabela");
        }
        return tabela.value();
    }
}
