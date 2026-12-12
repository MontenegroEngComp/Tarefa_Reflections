package reflections;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public class MontadorDeConsulta {

    // Monta só o texto do comando: o nome da tabela vem da anotação, e as colunas, dos atributos da classe.
    public static String montarSelect(Class<?> classe) {
        String tabela = LeitorDeTabela.lerNome(classe);

        List<String> colunas = new ArrayList<>();
        for (Field campo : classe.getDeclaredFields()) {
            // Atributos static são da classe, e os sintéticos são criados pelo compilador: nenhum deles é uma coluna.
            if (!Modifier.isStatic(campo.getModifiers()) && !campo.isSynthetic()) {
                colunas.add(campo.getName());
            }
        }

        if (colunas.isEmpty()) {
            throw new IllegalArgumentException(
                    "A classe " + classe.getSimpleName() + " não tem atributos para consultar");
        }
        return "SELECT " + String.join(", ", colunas) + " FROM " + tabela;
    }
}
