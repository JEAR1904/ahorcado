package servicios.puertos;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz unica de servicio de repositorio para operaciones CRUD basicas con inversion de dependencia.
 *
 * <p>Los orquestadores de casos de uso ({@code app.casosuso.*}) dependen exclusivamente
 * de esta abstraccion. Las implementaciones concretas basadas en archivos UTF-8 residen en
 * la capa {@code infraestructura.*}.</p>
 *
 * @param <T> tipo de entidad persistida
 * @param <I> tipo de identificador o clave de busqueda
 */
public interface Repositorio<T, I> {

    /**
     * Crea y persiste una nueva entidad.
     *
     * @param entidad entidad a almacenar (no nula)
     * @return entidad persistida
     * @throws IllegalArgumentException si {@code entidad} es nula o invalida
     * @throws IOException si ocurre un error de entrada/salida
     */
    T guardar(T entidad) throws IOException;

    /**
     * Busca una entidad por su identificador o clave.
     *
     * @param id identificador de busqueda (no nulo)
     * @return entidad encontrada, o vacio si no existe
     * @throws IllegalArgumentException si {@code id} es nulo
     * @throws IOException si ocurre un error de entrada/salida
     */
    Optional<T> buscarPorId(I id) throws IOException;

    /**
     * Obtiene todas las entidades almacenadas.
     *
     * @return lista inmutable de entidades (vacia si no existen registros)
     * @throws IOException si ocurre un error de entrada/salida
     */
    List<T> listarTodos() throws IOException;

    /**
     * Actualiza una entidad existente identificada por {@code id}.
     *
     * @param id identificador de la entidad (no nulo)
     * @param entidad nuevos datos de la entidad (no nula)
     * @return entidad actualizada
     * @throws IllegalArgumentException si {@code id} o {@code entidad} son nulos o invalidos
     * @throws IOException si ocurre un error de entrada/salida
     */
    T actualizar(I id, T entidad) throws IOException;

    /**
     * Elimina una entidad por su identificador.
     *
     * @param id identificador de la entidad a eliminar (no nulo)
     * @return {@code true} si existia y fue eliminada; {@code false} en caso contrario
     * @throws IllegalArgumentException si {@code id} es nulo
     * @throws IOException si ocurre un error de entrada/salida
     */
    boolean eliminarPorId(I id) throws IOException;
}
