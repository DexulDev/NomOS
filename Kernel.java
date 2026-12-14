import java.io.File;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;

/**
 *
 * @author Club Penguin
 * @version 0.1
 */
public class Kernel
{
    protected NomOS sistema;
    private boolean sesion;
    private String usuario;
    private String contra;
    private int quantum;
    private AdministradorDispositivos admin;
    private SistemaArchivo archivos;
    private MonitorSeguridad monitor;
    private static final int MaxUsuarios = 10;
    private Usuario[] usuarios;
    private int cantidadUsuarios;
    private File archivoUsuarios;
    private ControladorDisco disco;

    public Kernel(){
        sistema = new NomOS();
        sesion = false;
        usuario = null;
        contra = null;
        archivos = new SistemaArchivo();
        usuarios = new Usuario[MaxUsuarios];
        cantidadUsuarios = 0;
        archivoUsuarios = new File("usuarios.txt");
        if(archivoUsuarios.exists()) cargarUsuarios();
        if(cantidadUsuarios == 0){
            //solo la primera vez: los 3 perfiles que pide la práctica
            agregar("admin", "admin123", "admin");
            agregar("alumno", "alumno123", "alumnos");
            agregar("invitado", "invitado123", "invitados");
            guardarUsuarios();
        }
        monitor = new MonitorSeguridad("seguridad.txt", usuarios);
        String[] nombresRecursos = monitor.getNombresRecursos();
        for(int i = 0;i<nombresRecursos.length; i++){
            archivos.crear(nombresRecursos[i]);
            archivos.escribir(nombresRecursos[i], monitor.getContenido(nombresRecursos[i]));
        }
        admin = new AdministradorDispositivos(10);
        admin.registrar("/dev/teclado", new ControladorTeclado());
        admin.registrar("/dev/pantalla", new ControladorPantalla());
        disco = new ControladorDisco("disco0.txt");
        admin.registrar("/dev/disco0", disco);
    }

    //Diseño de los menús
    private static final int Ancho = 36;

    private String repetir(String texto, int veces){
        String resultado = "";
        for(int i = 0;i<veces; i++) resultado += texto;
        return resultado;
    }

    //una línea de la caja, rellenada para que los bordes queden alineados
    private String fila(String texto){
        if(texto.length() > Ancho) texto = texto.substring(0, Ancho);
        while(texto.length() < Ancho) texto += " ";
        return "║" + texto + "║\n";
    }

    private String centrar(String texto){
        if(texto.length() >= Ancho) return texto;
        return repetir(" ", (Ancho - texto.length()) / 2) + texto;
    }

    private String techo(){
        return "╔" + repetir("═", Ancho) + "╗\n";
    }

    private String division(){
        return "╠" + repetir("═", Ancho) + "╣\n";
    }

    private String piso(){
        return "╚" + repetir("═", Ancho) + "╝\n";
    }

    private String caja(String titulo, String[] lineas){
        String caja = techo() + fila(centrar(sistema.getNombre() + "  v" + sistema.getVersion())) +
                      division() + fila(centrar(titulo)) + division() + fila("");
        for(int i = 0;i<lineas.length; i++) caja += fila("  " + lineas[i]);
        return caja + fila("") + piso();
    }

    public String getGrupo(){
        int i = buscarUsuario(usuario);
        return i == -1 ? "-" : usuarios[i].getGrupo();
    }

    public String menu(){
        String[] o = {
            "[1] Cargar OS",
            "[2] BIOS",
            "[3] Acerca de",
            "",
            "[s] Salir"
        };
        return caja("BIENVENIDO", o);
    }

    public String login(){
        String[] o = {
            "[1] Iniciar sesión",
            "[2] Guardar usuario",
            "",
            "[s] Regresar"
        };
        return caja("Sesión", o);
    }

    public String pantallaUsuario(){
        String[] o = {"Ingresa el usuario:"};
        return caja("Entrar", o);
    }

    public String inicioSesion(){
        String[] o = {"Ingresa la contraseña:"};
        return caja("Entrar", o);
    }

    public String crearUsuario(){
        String[] o = {"Ingresa el nombre:"};
        return caja("Crear usuario", o);
    }

    public String crearContra(){
        String[] o = {"Ingresa la contraseña:"};
        return caja("Crear usuario", o);
    }

    public String pantallaGrupo(){
        String[] o = {
            "Ingresa el grupo:",
            "",
            "(ej. alumnos, invitados)"
        };
        return caja("Crear usuario", o);
    }

    public String bios(){
        String[] o = {
            "Fabricante:    NomOS Inc.",
            "Modelo:        NomOS Virtual PC",
            "Versión BIOS:  1.0.0",
            "Fecha:         06/09/2026",
            "",
            "Boot:          Habilitado",
            "Estado:        OK"
        };
        return caja("BIOS", o);
    }

    public String about(){
        String[] o = {
            "Materia:",
            "Sistemas Operativos",
            "",
            "Unidad VI",
            "",
            "Equipo: Club Penguin",
            "",
            "Maestra:",
            "Reyna Jarquin Valverde"
        };
        return caja("Acerca de", o);
    }

    public String iniciado(){
        String[] o = {
            "Usuario: " + usuario + " · Grupo: " + getGrupo(),
            "",
            "[1] Información del sistema",
            "[2] Admon. de procesos",
            "[3] Admon. de memoria",
            "[4] Dispositivos E/S",
            "[5] Sistema de archivos",
            "[6] Protección y seguridad",
            "",
            "[s] Salir"
        };
        return caja("Menú principal", o);
    }

    public String informacionSistema(){
        String[] o = {
            "Usuario:   " + usuario,
            "Grupo:     " + getGrupo(),
            "Sistema:   " + sistema.getNombre(),
            "Versión:   " + sistema.getVersion(),
            "",
            "CPU:       NomCore i9 Virtual",
            "Núcleos:   8",
            "RAM:       16384 MB",
            "Disco:     512 GB SSD",
            "Virtual:   512 bytes",
            "",
            "Estado:    OK"
        };
        return caja("Información del sistema", o);
    }

    public String postProceso(){
        String[] o = {
            "[1] Round Robin",
            "[2] Transición",
            "",
            "[s] Regresar"
        };
        return caja("Procesos", o);
    }

    public String menuMemoria(){
        String[] o = {
            "[1] Primer ajuste",
            "[2] Mejor ajuste",
            "[3] Peor ajuste",
            "[4] Todos",
            "",
            "[s] Regresar"
        };
        return caja("Memoria", o);
    }

    public String menuDispositivos(){
        String[] o = {
            "[1] Abrir",
            "[2] Escribir",
            "[3] Leer",
            "[4] Cerrar",
            "",
            "[s] Regresar"
        };
        return caja("Dispositivos E/S", o);
    }

    public String menuArchivos(){
        String[] o = {
            "[1] Crear",
            "[2] Escribir",
            "[3] Leer",
            "[4] Eliminar",
            "[5] Listar directorio",
            "[6] Mapa del disco",
            "[7] Ejecutar",
            "",
            "[s] Regresar"
        };
        return caja("Sistema de archivos", o);
    }

    public String menuSeguridad(){
        String[] o = {
            "[1] Ver permisos",
            "[2] Comandos (chmod/chown/chgrp)",
            "",
            "[s] Regresar"
        };
        return caja("Protección y seguridad", o);
    }

    public String getUsuario(){
        return usuario;
    }

    public void setUsuario(String usuario){
        this.usuario = usuario;
    }

    public String getContra(){
        return ("********"); //Solo por poner un getter, porque el main no debería de saber la contraseña
    }

    public void setContra(String contra){
        this.contra = contra;
    }
    
    public String getSistemaNombre(){
        return sistema.getNombre();
    }

    public boolean getSesion(){
        return sesion;
    }

    public boolean iniciarSesion(String usuario, String contra){
        if(!monitor.autenticar(usuario, contra)) return false;
        this.usuario = usuario;
        sesion = true;
        return true;
    }

    public void cerrarSesion(){
        usuario = null;
        sesion = false;
    }

    public boolean validar(String contra){
        return this.contra != null && this.contra.equals(contra);
    }

    public String tablaEstados(Proceso[] procesos){
        String tabla = "No.  Proceso    Estado\n";
        for(int i = 0;i<procesos.length; i++){
            String nombre = procesos[i].getNombre();
            while(nombre.length()<10) nombre += " ";
            tabla += (i+1) + "    " + nombre + " " + procesos[i].getEstado() + "\n";
        }
        return tabla;
    }

    public String transicion(Proceso[] procesos, int indice, String opcion){
        Proceso pr = procesos[indice];
        String antes = pr.getEstado();
        String requerido = "";
        String nuevo = "";

        switch(opcion){
            case "1": requerido = "Creado"; nuevo = "Listo"; break;
            case "2": requerido = "Listo"; nuevo = "Ejecutando"; break;
            case "3": requerido = "Ejecutando"; nuevo = "Listo"; break;
            case "4": requerido = "Ejecutando"; nuevo = "Bloqueado"; break;
            case "5": requerido = "Bloqueado"; nuevo = "Listo"; break;
            case "6": requerido = "Ejecutando"; nuevo = "Terminado"; break;
            default: return "Opción incorrecta...";
        }

        if(!antes.equals(requerido)){
            return "Transición no válida: " + pr.getNombre() + " está " + antes + " y esta acción pide " + requerido + ".";
        }

        if(nuevo.equals("Ejecutando")){
            for(int i = 0;i<procesos.length; i++){
                if(procesos[i].getEstado().equals("Ejecutando")){
                    return "Transición no válida: " + procesos[i].getNombre() + " ya está Ejecutando (solo hay una CPU).";
                }
            }
        }

        pr.setEstado(nuevo);
        return cambio(pr, antes);
    }

    //Apartado de procesos
    
    private boolean sincronizar(Proceso[] colaProcesos, int i){
        if(colaProcesos[i].getEstado().equals("Creado")) colaProcesos[i].setEstado("Listo");
        if(!colaProcesos[i].tieneTrabajo()){
            colaProcesos[i].setEstado("Terminado");
            return false;
        }
        return colaProcesos[i].getEstado().equals("Listo");
    }
    
    public Proceso[] crearProcesos(int cantidad, int[] rafagas, String[] nombres, int quantum){
        Proceso[] colaProcesos = new Proceso[cantidad];

        for(int i = 0;i<cantidad; i++){
            colaProcesos[i] = new Proceso(usuario, (int)(Math.random()*300)+ 1, (int)(Math.random()*1500)+ 1, nombres[i], rafagas[i]);
            colaProcesos[i].setPID(Integer.toString(i*10+1));
            colaProcesos[i].setUsuario(usuario);
            colaProcesos[i].getHilo().setTiempoRafaga(colaProcesos[i].getTiempoCPU());
        }

        this.quantum = quantum;
        if(quantum<1) quantum = 1;
        return colaProcesos;
    }
    
    public String planificador(Proceso[] colaProcesos, Thread[] colaHilos, int quantum){
        String salida = "PID  Usuario    Ráfaga     Memoria  Direccion\n";
        Proceso[] orden = new Proceso[colaProcesos.length];
        int totalRafaga = 0;
        int totalEspera = 0;

        for(int i = 0;i<colaProcesos.length; i++){
            orden[i] = colaProcesos[i];
            totalRafaga += colaProcesos[i].getTiempoCPU();
            salida += colaProcesos[i].toString() + "\n";
        }
        salida += "\nQuantum: " + quantum + " ms\n\n";

        salida += "Transición de estados:\n" + estados(orden);
        for(int i = 0;i<colaProcesos.length; i++){
            String antes = colaProcesos[i].getEstado();
            sincronizar(colaProcesos, i);
            salida += cambio(colaProcesos[i], antes);
        }
        salida += estados(orden) + "\n";
        String barras = "|";
        String tiempos = "0";
        int reloj = 0;
        int activos = colaProcesos.length;

        while(activos>0){
            Proceso pr = colaProcesos[0];
            if(sincronizar(colaProcesos, 0)){
                String antes = pr.getEstado();
                pr.setEstado("Ejecutando");
                salida += cambio(pr, antes) + estados(orden);
                pr.getHilo().setQuantum(quantum);
                colaHilos[0] = new Thread(pr.getHilo());
                int inicio = reloj;
                colaHilos[0].start();
                try {
                    colaHilos[0].join();
                } catch (InterruptedException e) {
                }
                int uso = pr.getHilo().getUso();
                reloj += uso;

                salida += "[" + inicio + "-" + reloj + " ms] " + pr.getNombre() + " ejecutó " + uso + " ms, restan " + pr.getHilo().getTiempoRafaga() + " ms";

                pr.setEstado("Listo");
                boolean sigue = sincronizar(colaProcesos, 0);
                rotar(colaProcesos, activos);

                if(!sigue){
                    activos--;
                    totalEspera += reloj - pr.getTiempoCPU();
                    salida += " -> TERMINADO\n";
                }else{
                    salida += " -> vuelve a la cola\n";
                }
                salida += cambio(pr, "Ejecutando") + estados(orden) + "\n";

                String celda = " " + pr.getNombre();
                while(celda.length()<7) celda += " ";
                celda += "|";
                barras += celda;
                String t = "" + reloj;
                for(int j = 0;j<celda.length()-t.length(); j++) tiempos += " ";
                tiempos += t;
            }else{
                rotar(colaProcesos, activos);
                activos--;
            }
        }

        salida += "ms" + "\nDiagrama de Gantt:\n" + barras + "\n" + tiempos + "\n" + "\nTiempo promedio de espera: " + (double)totalEspera/colaProcesos.length + "ms";
        return salida;
    }
    private void rotar(Proceso[] colaProcesos, int activos){
        Proceso primero = colaProcesos[0];
        for(int i = 0;i<activos-1; i++) colaProcesos[i] = colaProcesos[i+1];
        colaProcesos[activos-1] = primero;
    }

    
    private String cambio(Proceso pr, String antes){
        return "   " + pr.getNombre() + ": " + antes + " -> " + pr.getEstado() + "\n";
    }

    private String estados(Proceso[] procesos){
        String linea = "   Estados:";
        for(int i = 0;i<procesos.length; i++) linea += " " + procesos[i].getNombre() + "=" + procesos[i].getEstado();
        return linea + "\n";
    }

    private int elegir(Proceso[] procesos, String estado){
        int cuantos = 0;
        for(int i = 0;i<procesos.length; i++){
            if(procesos[i].getEstado().equals(estado)) cuantos++;
        }
        if(cuantos==0) return -1;
        int sorteo = (int)(Math.random()*cuantos);
        for(int i = 0;i<procesos.length; i++){
            if(procesos[i].getEstado().equals(estado)){
                if(sorteo==0) return i;
                sorteo--;
            }
        }
        return -1;
    }

    private int bloqueadoMasAntiguo(Proceso[] procesos, int[] bloqueadoDesde){
        int elegido = -1;
        for(int i = 0;i<procesos.length; i++){
            if(procesos[i].getEstado().equals("Bloqueado") && (elegido==-1 || bloqueadoDesde[i]<bloqueadoDesde[elegido])) elegido = i;
        }
        return elegido;
    }

    private String despachar(Proceso[] procesos, int i){
        String antes = procesos[i].getEstado();
        procesos[i].setEstado("Ejecutando");
        return cambio(procesos[i], antes);
    }

    public String transicionAutomatica(Proceso[] procesos, int quantum){
        int paso = quantum;
        if(paso<1) paso = 1;
        int[] bloqueadoDesde = new int[procesos.length];
        int activos = procesos.length;
        int tick = 0;
        String salida = "Transición automática (1 tick = " + paso + " ms)\n\n";

        salida += "Tick 0\n" + estados(procesos);
        for(int i = 0;i<procesos.length; i++){
            String antes = procesos[i].getEstado();
            procesos[i].setEstado("Listo");
            salida += cambio(procesos[i], antes);
        }
        salida += estados(procesos);
        salida += despachar(procesos, elegir(procesos, "Listo")) + estados(procesos) + "\n";

        while(activos>0){
            tick++;
            salida += "Tick " + tick + "\n";
            int actual = elegir(procesos, "Ejecutando");
            Proceso pr = procesos[actual];
            int dado = (int)(Math.random()*100)+1;

            if(dado<30){
                salida += pr.getNombre() + " se bloquea\n";
                pr.setEstado("Bloqueado");
                bloqueadoDesde[actual] = tick;
                salida += cambio(pr, "Ejecutando");
                int nuevo = elegir(procesos, "Listo");
                if(nuevo!=-1) salida += despachar(procesos, nuevo);
            }else{
                int antes = pr.getHilo().getTiempoRafaga();
                int uso = Math.min(paso, antes);
                pr.getHilo().setTiempoRafaga(antes-uso);
                salida += "   Dado: " + dado + " -> " + pr.getNombre() + " ejecutó " + uso + " ms, restan " + (antes-uso) + " ms\n";
                if(!pr.tieneTrabajo()){
                    pr.setEstado("Terminado");
                    activos--;
                    salida += cambio(pr, "Ejecutando");
                    int nuevo = elegir(procesos, "Listo");
                    if(nuevo!=-1) salida += despachar(procesos, nuevo);
                    int liberado = bloqueadoMasAntiguo(procesos, bloqueadoDesde);
                    if(liberado!=-1){
                        procesos[liberado].setEstado("Listo");
                        salida += cambio(procesos[liberado], "Bloqueado");
                    }
                }
            }

            if(activos>0 && elegir(procesos, "Ejecutando")==-1){
                int nuevo = elegir(procesos, "Listo");
                if(nuevo!=-1){
                    salida += despachar(procesos, nuevo);
                }else{
                    int rescatado = elegir(procesos, "Bloqueado");
                    procesos[rescatado].setEstado("Listo");
                    salida += "   Todos están bloqueados, se libera uno al azar\n" + cambio(procesos[rescatado], "Bloqueado");
                    salida += despachar(procesos, rescatado);
                }
            }
            salida += estados(procesos) + "\n";
        }

        salida += "Todos los procesos terminaron en " + tick + " ticks.";
        return salida;
    }

    //Dispositivos

    public void setTamañoDisco(int tamaño){
        disco.setTamaño(tamaño);
    }

    public String tablaDispositivos(){
        return admin.tabla();
    }

    public String abrirDispositivo(String nombre){
        return admin.abrir(nombre);
    }

    public String escribirDispositivo(String nombre, String datos){
        return admin.escribir(nombre, datos);
    }

    public String leerDispositivo(String nombre){
        return admin.leer(nombre);
    }

    public String cerrarDispositivo(String nombre){
        return admin.cerrar(nombre);
    }

    //Usuarios
    private int buscarUsuario(String nombre){
        for(int i = 0;i<cantidadUsuarios; i++){
            if(usuarios[i].getNombre().equals(nombre)) return i;
        }
        return -1;
    }

    private void agregar(String nombre, String contra, String grupo){
        usuarios[cantidadUsuarios] = new Usuario(nombre, contra, grupo);
        cantidadUsuarios++;
    }

    private void cargarUsuarios(){
        try {
            BufferedReader br = new BufferedReader(new FileReader(archivoUsuarios));
            String linea = br.readLine();
            while(linea != null && cantidadUsuarios < MaxUsuarios){
                String[] partes = linea.split(";");
                if(partes.length == 3){
                    agregar(partes[0], partes[1], partes[2]);
                }else if(partes.length == 2){ //archivo de la versión anterior, sin grupo
                    String grupo = "alumnos";
                    if(partes[0].equals("admin")) grupo = "admin";
                    if(partes[0].equals("invitado")) grupo = "invitados";
                    agregar(partes[0], partes[1], grupo);
                }
                linea = br.readLine();
            }
            br.close();
        } catch (IOException e) {
            cantidadUsuarios = 0;
        }
    }

    private boolean guardarUsuarios(){
        try {
            FileWriter fw = new FileWriter(archivoUsuarios);
            for(int i = 0;i<cantidadUsuarios; i++){
                fw.write(usuarios[i].getNombre() + ";" + usuarios[i].getContra() + ";" + usuarios[i].getGrupo() + "\n");
            }
            fw.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public String guardarUsuario(String nombre, String contra, String grupo){
        if(nombre.trim().length() == 0 || contra.length() == 0 || grupo.trim().length() == 0) return "El usuario, la contraseña y el grupo no pueden estar vacíos...";
        if(nombre.contains(" ") || nombre.contains(";") || grupo.contains(" ") || grupo.contains(";") || contra.contains(";")) return "El usuario y el grupo no pueden llevar espacios ni ';', y la contraseña no puede llevar ';'.";
        if(buscarUsuario(nombre) != -1) return "El usuario " + nombre + " ya existe.";
        if(cantidadUsuarios == MaxUsuarios) return "Ya no caben más usuarios (máximo " + MaxUsuarios + ").";
        agregar(nombre, contra, grupo);
        if(!guardarUsuarios()) return "Usuario " + nombre + " guardado, pero no se pudo escribir en el disco...";
        return "Usuario " + nombre + " guardado en el grupo " + grupo + ".";
    }

    //rellena o recorta el texto a 29 caracteres para que el cuadro no se desalinee
    private String linea(String texto){
        if(texto.length() > 29) texto = texto.substring(0, 29);
        while(texto.length() < 29) texto += " ";
        return "||" + texto + "||\n";
    }

    //Resto
    public String[] getLogo(){
        return sistema.getLogo();
    }

    public String getTerminal(){
        return sesion ? "\n[" + usuario + "@nomOS~]$ " :  "\n- ";
    }


    //Memoria
    public void asignarTamaños(Proceso[] procesos, int[] tamaños){
        for(int i = 0; i<procesos.length; i++) procesos[i].setTamaño(tamaños[i]);
    }

    //se crea una Memoria nueva en cada uno
    public String memoria(String opcion, int[] cuadros, Proceso[] procesos, int total){
        switch(opcion){
            case "1": return new Memoria(cuadros.length, cuadros).primerAjuste(procesos, total);
            case "2": return new Memoria(cuadros.length, cuadros).mejorAjuste(procesos, total);
            case "3": return new Memoria(cuadros.length, cuadros).peorAjuste(procesos, total);
            case "4":
                return new Memoria(cuadros.length, cuadros).primerAjuste(procesos, total) + "\n\n" +
                       new Memoria(cuadros.length, cuadros).mejorAjuste(procesos, total) + "\n\n" +
                       new Memoria(cuadros.length, cuadros).peorAjuste(procesos, total);
            default: return "Opción incorrecta...";
        }
    }

    public String crearArchivo(String nombre){
        String respuesta = archivos.crear(nombre);
        if(archivos.existe(nombre) && monitor.indiceRecurso(nombre) == -1){
            monitor.registrarRecurso(nombre, usuario);
        }
        return respuesta;
    }

    public String escribirArchivo(String nombre, String texto){
        String error = monitor.verificar(usuario, nombre, 'w');
        if(!error.equals("")) return error;
        return archivos.escribir(nombre, texto);
    }

    public String leerArchivo(String nombre){
        String error = monitor.verificar(usuario, nombre, 'r');
        if(!error.equals("")) return error;
        return archivos.leer(nombre);
    }

    public String eliminarArchivo(String nombre){
        String error = monitor.verificar(usuario, nombre, 'w');
        if(!error.equals("")) return error;
        String respuesta = archivos.eliminar(nombre);
        if(!archivos.existe(nombre)) monitor.eliminarRecurso(nombre);
        return respuesta;
    }

    public String ejecutarArchivo(String nombre){
        String error = monitor.verificar(usuario, nombre, 'x');
        if(!error.equals("")) return error;
        return "Ejecutando " + nombre + "...";
    }

    public String tablaPermisos(){
        return "Archivos (dueño, grupo y permisos)\n" + monitor.listado() + "\n" +
               (monitor.esAdmin(usuario) ? "Matriz de control de acceso (todos los usuarios)\n" : "Tus permisos efectivos\n") +
               monitor.tabla(usuario);
    }
    
    public String listarArchivos(){
        return archivos.listar();
    }

    public String mapaDisco(){
        return archivos.mapa();
    }

    public boolean esSudo(String comando){
        return comando.trim().startsWith("sudo ");
    }

    public String comando(String texto, String contra){
        String[] partes = texto.trim().split("\\s+");
        int inicio = 0;
        boolean sudo = false;
        if(partes[0].equals("sudo")){
            sudo = true;
            inicio = 1;
        }
        String uso = "Comando no reconocido. Uso: [sudo] chmod <modo> <archivo> | chown <usuario> <archivo> | chgrp <grupo> <archivo>";
        if(partes.length - inicio != 3) return uso;
        String orden = partes[inicio];
        if(!orden.equals("chmod") && !orden.equals("chown") && !orden.equals("chgrp")) return uso;
        if(!sudo) return orden + ": permiso denegado. Usa sudo para ejecutarlo.";
        if(!monitor.autenticar(usuario, contra)) return "sudo: contraseña incorrecta.";
        if(!monitor.esAdmin(usuario)) return usuario + " no está en el archivo sudoers.";
        if(orden.equals("chmod")) return monitor.chmod(partes[inicio+1], partes[inicio+2]);
        if(orden.equals("chown")) return monitor.chown(partes[inicio+1], partes[inicio+2]);
        return monitor.chgrp(partes[inicio+1], partes[inicio+2]);
    }
}
