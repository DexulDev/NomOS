/**
 *
 * @author Club Penguin
 * @version 0.3
 */
public class Usuario
{
    private String nombre;
    private String contra;
    private String grupo;

    public Usuario(String nombre, String contra, String grupo){
        this.nombre = nombre;
        this.contra = contra;
        this.grupo = grupo;
    }

    public String getNombre(){
        return nombre;
    }

    public String getContra(){
        return contra;
    }

    public String getGrupo(){
        return grupo;
    }

    public boolean validar(String contra){
        return this.contra.equals(contra);
    }
}
