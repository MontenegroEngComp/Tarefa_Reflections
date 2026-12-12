package reflections;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Informa em qual tabela do banco de dados os objetos da classe seriam salvos.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Tabela {

    /**
     * Nome da tabela. É obrigatório, porque não tem valor padrão.
     */
    String value();
}
