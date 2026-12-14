import java.io.File;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;

/**
 *
 * @author Club Penguin
 * @version 0.3
 */
public class MonitorSeguridad
{
    public static final int MaxRecursos = 10;

    private Usuario[] usuarios; //es el mismo arreglo que guarda el Kernel
    private Recurso[] recursos;
    private int cantidadRecursos;
    private File archivo;

    public MonitorSeguridad(String ruta, Usuario[] usuarios){
        archivo = new File(ruta);
        this.usuarios = usuarios;
        valoresIniciales();
        if(archivo.exists()){
            try {
                cargar();
            } catch (RuntimeException e) {
                valoresIniciales(); //si el archivo está dañado o es de una versión vieja, se regresa a lo inicial
                guardar();
            }
        }else{
            guardar();
        }
    }

    //cuenta los usuarios que hay en el arreglo del Kernel
    private int cantidadUsuarios(){
        int n = 0;
        while(n < usuarios.length && usuarios[n] != null) n++;
        return n;
    }

    private void valoresIniciales(){
        recursos = new Recurso[MaxRecursos];
        recursos[0] = new Recurso("notas.txt", "Calificaciones: 95 90 100", "alumno", "alumnos", "rw-r-----");
        recursos[1] = new Recurso("sistema.exe", "Programa del sistema NomOS", "admin", "alumnos", "rwxr-x---");
        recursos[2] = new Recurso("publico.txt", "Bienvenidos a NomOS", "admin", "alumnos", "rwxr--r--");
        cantidadRecursos = 3;
    }

    //Persistencia: una línea por archivo -> nombre;dueño;grupo;permisos
    private boolean guardar(){
        try {
            FileWriter fw = new FileWriter(archivo);
            for(int j = 0;j<cantidadRecursos; j++){
                fw.write(recursos[j].getNombre() + ";" + recursos[j].getPropietario() + ";" +
                         recursos[j].getGrupo() + ";" + recursos[j].getPermisos() + "\n");
            }
            fw.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private void cargar(){
        Recurso[] base = {recursos[0], recursos[1], recursos[2]};
        Recurso[] leidos = new Recurso[MaxRecursos];
        int total = 0;
        try {
            BufferedReader br = new BufferedReader(new FileReader(archivo));
            String linea = br.readLine();
            while(linea != null){
                if(total == MaxRecursos) throw new RuntimeException("Archivo de seguridad dañado");
                String[] partes = linea.split(";");
                if(partes.length != 4 || !valido(partes[3])) throw new RuntimeException("Archivo de seguridad dañado");
                String contenido = "";
                for(int k = 0;k<base.length; k++){
                    if(base[k].getNombre().equals(partes[0])) contenido = base[k].getContenido();
                }
                leidos[total] = new Recurso(partes[0], contenido, partes[1], partes[2], partes[3]);
                total++;
                linea = br.readLine();
            }
            br.close();
        } catch (IOException e) {
            throw new RuntimeException("Archivo de seguridad dañado");
        }
        recursos = leidos;
        cantidadRecursos = total;
    }

    //Búsquedas
    private int indiceUsuario(String nombre){
        for(int i = 0;i<cantidadUsuarios(); i++){
            if(usuarios[i].getNombre().equals(nombre)) return i;
        }
        return -1;
    }

    public int indiceRecurso(String nombre){
        for(int j = 0;j<cantidadRecursos; j++){
            if(recursos[j].getNombre().equals(nombre)) return j;
        }
        return -1;
    }

    private boolean existeGrupo(String grupo){
        for(int i = 0;i<cantidadUsuarios(); i++){
            if(usuarios[i].getGrupo().equals(grupo)) return true;
        }
        return false;
    }

    //Autenticación
    public boolean autenticar(String usuario, String contra){
        int u = indiceUsuario(usuario);
        return u != -1 && usuarios[u].validar(contra);
    }

    //el primer usuario (admin) es como root en Linux
    public boolean esAdmin(String usuario){
        return usuario != null && usuarios[0] != null && usuario.equals(usuarios[0].getNombre());
    }

    //Autorización: igual que en Linux, primero dueño, luego grupo y al final otros
    private String permisoEfectivo(int u, int r){
        if(u == 0) return "rwx"; //root
        Recurso recurso = recursos[r];
        String permisos = recurso.getPermisos();
        if(usuarios[u].getNombre().equals(recurso.getPropietario())) return permisos.substring(0, 3);
        if(usuarios[u].getGrupo().equals(recurso.getGrupo())) return permisos.substring(3, 6);
        return permisos.substring(6, 9);
    }

    //devuelve "" si está permitido, o el mensaje de error
    public String verificar(String usuario, String recurso, char permiso){
        int r = indiceRecurso(recurso);
        if(r == -1) return "Archivo inexistente...";
        int u = indiceUsuario(usuario);
        if(u == -1) return "Usuario inexistente...";
        String celda = permisoEfectivo(u, r);
        if(celda.charAt("rwx".indexOf(permiso)) == permiso) return "";
        return "Permiso denegado: " + usuario + " no tiene '" + permiso + "' sobre " + recurso + " (" + celda + ").";
    }

    //Recursos
    public boolean registrarRecurso(String nombre, String creador){
        if(cantidadRecursos == MaxRecursos || indiceRecurso(nombre) != -1) return false;
        int u = indiceUsuario(creador);
        String grupo = u == -1 ? "alumnos" : usuarios[u].getGrupo();
        recursos[cantidadRecursos] = new Recurso(nombre, "", creador, grupo, "rwxr--r--");
        cantidadRecursos++;
        guardar();
        return true;
    }

    public boolean eliminarRecurso(String nombre){
        int r = indiceRecurso(nombre);
        if(r == -1) return false;
        for(int j = r;j<cantidadRecursos-1; j++) recursos[j] = recursos[j+1];
        recursos[cantidadRecursos-1] = null;
        cantidadRecursos--;
        guardar();
        return true;
    }

    public String[] getNombresRecursos(){
        String[] nombres = new String[cantidadRecursos];
        for(int j = 0;j<cantidadRecursos; j++) nombres[j] = recursos[j].getNombre();
        return nombres;
    }

    public String getContenido(String nombre){
        int r = indiceRecurso(nombre);
        return r == -1 ? "" : recursos[r].getContenido();
    }

    //chmod con 3 dígitos (dueño, grupo, otros) o 9 letras
    public String chmod(String modo, String nombre){
        int r = indiceRecurso(nombre);
        if(r == -1) return "chmod: no existe el archivo " + nombre;
        String permisos = convertir(modo);
        if(permisos == null) return "chmod: modo inválido (usa 3 dígitos como 750 o 9 letras como rwxr-x---).";
        recursos[r].setPermisos(permisos);
        if(!guardar()) return "chmod: se aplicó, pero no se pudo guardar en disco...";
        return "Permisos de " + nombre + ": -" + permisos + " (dueño " + recursos[r].getPropietario() + ", grupo " + recursos[r].getGrupo() + ").";
    }

    public String chown(String usuario, String nombre){
        int r = indiceRecurso(nombre);
        if(r == -1) return "chown: no existe el archivo " + nombre;
        if(indiceUsuario(usuario) == -1) return "chown: no existe el usuario " + usuario;
        recursos[r].setPropietario(usuario);
        if(!guardar()) return "chown: se aplicó, pero no se pudo guardar en disco...";
        return "El dueño de " + nombre + " ahora es " + usuario + ".";
    }

    public String chgrp(String grupo, String nombre){
        int r = indiceRecurso(nombre);
        if(r == -1) return "chgrp: no existe el archivo " + nombre;
        if(!existeGrupo(grupo)) return "chgrp: no existe el grupo " + grupo;
        recursos[r].setGrupo(grupo);
        if(!guardar()) return "chgrp: se aplicó, pero no se pudo guardar en disco...";
        return "El grupo de " + nombre + " ahora es " + grupo + ".";
    }

    private String convertir(String modo){
        if(modo.length() == 9) return valido(modo) ? modo : null;
        if(modo.length() != 3) return null;
        String permisos = "";
        for(int i = 0;i<3; i++){
            char d = modo.charAt(i);
            if(d < '0' || d > '7') return null;
            int n = d - '0';
            if(n >= 4){ permisos += "r"; n -= 4; }else permisos += "-";
            if(n >= 2){ permisos += "w"; n -= 2; }else permisos += "-";
            permisos += (n == 1) ? "x" : "-";
        }
        return permisos;
    }

    private boolean valido(String p){
        if(p.length() != 9) return false;
        for(int i = 0;i<9; i += 3){
            if(p.charAt(i) != 'r' && p.charAt(i) != '-') return false;
            if(p.charAt(i+1) != 'w' && p.charAt(i+1) != '-') return false;
            if(p.charAt(i+2) != 'x' && p.charAt(i+2) != '-') return false;
        }
        return true;
    }

    //Vistas
    private String rellenar(String texto, int largo){
        while(texto.length()<largo) texto += " ";
        return texto;
    }

    //lo ve todo el mundo, como un ls -l
    public String listado(){
        String texto = rellenar("Permisos", 12) + rellenar("Dueño", 11) + rellenar("Grupo", 11) + "Archivo\n";
        for(int j = 0;j<cantidadRecursos; j++){
            texto += rellenar("-" + recursos[j].getPermisos(), 12) + rellenar(recursos[j].getPropietario(), 11) +
                     rellenar(recursos[j].getGrupo(), 11) + recursos[j].getNombre() + "\n";
        }
        return texto;
    }

    //matriz de control de acceso: filas = usuarios, columnas = archivos
    private String[][] construirMatriz(){
        int n = cantidadUsuarios();
        String[][] matriz = new String[n][cantidadRecursos];
        for(int i = 0;i<n; i++){
            for(int j = 0;j<cantidadRecursos; j++) matriz[i][j] = permisoEfectivo(i, j);
        }
        return matriz;
    }

    //el admin ve a todos los usuarios; los demás solo su propia fila
    public String tabla(String usuario){
        String[][] matriz = construirMatriz();
        boolean todos = esAdmin(usuario);
        String texto = rellenar("Archivo", 16);
        for(int i = 0;i<matriz.length; i++){
            if(todos || usuarios[i].getNombre().equals(usuario)) texto += rellenar(usuarios[i].getNombre(), 12);
        }
        texto += "\n";
        for(int j = 0;j<cantidadRecursos; j++){
            texto += rellenar(recursos[j].getNombre(), 16);
            for(int i = 0;i<matriz.length; i++){
                if(todos || usuarios[i].getNombre().equals(usuario)) texto += rellenar(matriz[i][j], 12);
            }
            texto += "\n";
        }
        return texto;
    }
}
