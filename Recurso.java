/**
 *
 * @author Club Penguin
 * @version 0.3
 */
public class Recurso
{
    private String nombre;
    private String contenido;
    private String propietario;
    private String grupo;
    private String permisos; //9 caracteres: dueño, grupo y otros (rwxrwxrwx)

    public Recurso(String nombre, String contenido, String propietario, String grupo, String permisos){
        this.nombre = nombre;
        this.contenido = contenido;
        this.propietario = propietario;
        this.grupo = grupo;
        this.permisos = permisos;
    }

    public String getNombre(){
        return nombre;
    }

    public String getContenido(){
        return contenido;
    }

    public String getPropietario(){
        return propietario;
    }

    public String getGrupo(){
        return grupo;
    }

    public String getPermisos(){
        return permisos;
    }

    public void setPropietario(String propietario){
        this.propietario = propietario;
    }

    public void setGrupo(String grupo){
        this.grupo = grupo;
    }

    public void setPermisos(String permisos){
        this.permisos = permisos;
    }
}
