package ar.edu.undec.pendingtasks.adapter.persistencia.mapper;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.CursoEntity;
import ar.edu.undec.pendingtasks.core.dominio.Curso;
import org.springframework.stereotype.Component;

@Component
public class CursoDataMapper {

    public CursoEntity aEntidad(Curso curso) {
        return new CursoEntity(
                curso.getId(),
                curso.getCodigo(),
                curso.getTitulo(),
                curso.getCupoMaximo(),
                curso.getFechaInicio(),
                curso.getEstado(),
                curso.getArancel()
        );
    }

    public Curso aDominio(CursoEntity entidad) {
        return Curso.reconstituir(
                entidad.getId(),
                entidad.getCodigo(),
                entidad.getTitulo(),
                entidad.getCupoMaximo(),
                entidad.getFechaInicio(),
                entidad.getArancel(),
                entidad.getEstado()
        );
    }
}
