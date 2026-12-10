package ar.edu.undec.pendingtasks.adapter.persistencia.mapper;

import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.CursoEntity;
import ar.edu.undec.pendingtasks.adapter.persistencia.entidad.InscripcionEntity;
import ar.edu.undec.pendingtasks.core.dominio.Inscripcion;
import org.springframework.stereotype.Component;

@Component
public class InscripcionDataMapper {

    private final CursoDataMapper cursoDataMapper;

    public InscripcionDataMapper(CursoDataMapper cursoDataMapper) {
        this.cursoDataMapper = cursoDataMapper;
    }

    public InscripcionEntity aEntidad(Inscripcion inscripcion, CursoEntity cursoEntity) {
        return new InscripcionEntity(
                inscripcion.getId(),
                cursoEntity,
                inscripcion.getEstudianteEmail(),
                inscripcion.getEstudianteNombre(),
                inscripcion.getFechaInscripcion(),
                inscripcion.getEstado(),
                inscripcion.getMontoAbonado()
        );
    }

    public Inscripcion aDominio(InscripcionEntity entidad) {
        return Inscripcion.reconstituir(
                entidad.getId(),
                cursoDataMapper.aDominio(entidad.getCurso()),
                entidad.getEstudianteEmail(),
                entidad.getEstudianteNombre(),
                entidad.getFechaInscripcion(),
                entidad.getEstado(),
                entidad.getMontoAbonado()
        );
    }
}
