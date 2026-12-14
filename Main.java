
/**
 *
 * @author Club Penguin @version 0.1
 */
import java.util.Scanner;

public class Main{
    static Scanner sc = new Scanner(System.in);
    static int cantidadProcesos = 0;
    static String[] nombresProcesos = null;
    static int[] rafagasProcesos = null;
    static int quantumProcesos = 1;

    public static void main(String[] args){
        Kernel k = new Kernel();
        pantallaLogo(k);
        System.out.print("Presione enter para continuar.");
        sc.nextLine();
        while(true){
            clear();
            System.out.println(k.menu());
            terminal(k);
            switch(sc.nextLine()){
                case "1":
                    login(k);
                    break;
                case "2":
                    BIOS(k);
                    break;
                case "3":
                    about(k);
                    break;
                case "s":
                    clear();
                    System.out.println("Gracias por usar NomOS..."); return;
                default:
                    clear();
                    System.out.println("Opción incorrecta...");
                    System.out.println("Digite enter...");
                    terminal(k);
                    sc.nextLine();
            }    
        }
    }

    private static void clear(){
        for(int i = 0;i<200;i++){
            System.out.println();
        }
    }
    
    private static void login(Kernel k){
        String c;
        while(true){
            clear();
            System.out.println(k.login());
            terminal(k);
            switch(sc.nextLine()){
                case "1":
                    clear();
                    System.out.println(k.pantallaUsuario());
                    terminal(k);
                    String nombre = sc.nextLine();
                    clear();
                    System.out.println(k.inicioSesion());
                    terminal(k);
                    c = sc.nextLine();
                    if(k.iniciarSesion(nombre, c)){
                        clear();
                        iniciado(k);
                        k.cerrarSesion();
                    }else{
                        clear();
                        System.out.println("Usuario o contraseña incorrectos...");
                        System.out.println("Ingrese enter...");
                        terminal(k);
                        sc.nextLine();
                    }
                    break;
                case "2":
                    clear();
                    System.out.println(k.crearUsuario());
                    terminal(k);
                    String nuevo = sc.nextLine();
                    clear();
                    System.out.println(k.crearContra());
                    terminal(k);
                    String clave = sc.nextLine();
                    clear();
                    System.out.println(k.pantallaGrupo());
                    terminal(k);
                    String grupo = sc.nextLine();
                    clear();
                    System.out.println(k.guardarUsuario(nuevo, clave, grupo));
                    System.out.println("Ingrese enter...");
                    terminal(k);
                    sc.nextLine();
                    break;
                case "s":
                    return;
                default:
                    clear();
                    System.out.println("Opción incorrecta...");
                    System.out.println("Ingrese enter...");
                    terminal(k);
                    sc.nextLine();
                    break;
            }
        } 
    }

    private static void iniciado(Kernel k){
        while(true){
            clear();
            System.out.println(k.iniciado());
            terminal(k);
            switch(sc.nextLine()){
                case "1":
                    clear();
                    System.out.println(k.informacionSistema());
                    System.out.println("Ingrese enter para continuar...");
                    terminal(k);
                    sc.nextLine();
                    break;
                case "2":
                    capturarProcesos(k);
                    postProceso(k, cantidadProcesos, rafagasProcesos, nombresProcesos, quantumProcesos);
                    break;
                case "3":
                    if(nombresProcesos == null) capturarProcesos(k);
                    memoria(k, cantidadProcesos, rafagasProcesos, nombresProcesos, quantumProcesos);
                    break;
                case "4":
                    clear();
                    System.out.print("Tamaño del disco (MB): ");
                    terminal(k);
                    k.setTamañoDisco(Integer.parseInt(sc.nextLine()));
                    dispositivos(k);
                    break;
                case "5":
                    archivos(k);
                    break;
                case "6":
                    seguridad(k);
                    break;
                case "s":
                    return;
                default:
                    clear();
                    System.out.println("Opción incorrecta...");
                    System.out.println("Digite enter...");
                    terminal(k);
                    sc.nextLine();
                    break;
            }
        }
    }
 
    private static void BIOS(Kernel k){
        clear();
        System.out.println(k.bios());
        System.out.println("Ingrese enter para continuar...");
        terminal(k);
        sc.nextLine();
    }

    private static void about(Kernel k){
        clear();
        System.out.println(k.about());
        System.out.println("Ingrese enter para continuar...");
        terminal(k);
        sc.nextLine();
    }
    
    private static void pantallaLogo(Kernel k){
        for(int i = 0;i<k.getLogo().length;i++){
            System.out.println(k.getLogo()[i]);
        }
        System.out.println("\n");
    }
    
    private static void terminal(Kernel k){
        System.out.print(k.getTerminal());
    }

    private static void postProceso(Kernel k, int cantidad, int[] rafagas, String[] nombres, int quantum){
        while(true){
            clear();
            System.out.println(k.postProceso());
            terminal(k);
            switch(sc.nextLine()){
                case "1":
                    Proceso[] procesos = k.crearProcesos(cantidad, rafagas, nombres, quantum);
                    clear();
                    System.out.println(k.planificador(procesos, new Thread[cantidad], quantum));
                    System.out.println("Ingrese enter para continuar...");
                    terminal(k);
                    sc.nextLine();
                    break;
                case "2":
                    Proceso[] simulados = k.crearProcesos(cantidad, rafagas, nombres, quantum);
                    clear();
                    System.out.println(k.transicionAutomatica(simulados, quantum));
                    System.out.println("Ingrese enter para continuar...");
                    terminal(k);
                    sc.nextLine();
                    break;
                case "s":
                    return;
                default:
                    clear();
                    System.out.println("Opción incorrecta...");
                    System.out.println("Digite enter...");
                    terminal(k);
                    sc.nextLine();
                    break;
            }
        }
    }

    private static void memoria(Kernel k, int cantidad, int[] rafagas, String[] nombres, int quantum){
        clear();
        System.out.print("Ingrese la memoria total: ");
        terminal(k);
        int total = Integer.parseInt(sc.nextLine());

        clear();
        System.out.print("Cantidad de cuadros: ");
        terminal(k);
        int cantidadCuadros = Integer.parseInt(sc.nextLine());

        //el último cuadro toma lo que sobra
        int[] cuadros = new int[cantidadCuadros];
        int suma = 0;
        for(int i = 0; i<cantidadCuadros-1; i++){
            clear();
            System.out.print("Ingrese el valor del cuadro " + (i+1) + ": ");
            terminal(k);
            cuadros[i] = Integer.parseInt(sc.nextLine());
            suma += cuadros[i];
        }
        cuadros[cantidadCuadros-1] = total - suma;

        if(cuadros[cantidadCuadros-1] <= 0){
            clear();
            System.out.println("Los cuadros exceden la memoria total...");
            System.out.println("Ingrese enter para continuar...");
            terminal(k);
            sc.nextLine();
            return;
        }

        // reutiliza los nombres de los procesos ya capturados, solo pide el tamaño
        int[] tamaños = new int[cantidad];
        for(int i = 0; i<cantidad; i++){
            clear();
            System.out.print("Ingrese el tamaño del proceso " + nombres[i] + ": ");
            terminal(k);
            tamaños[i] = Integer.parseInt(sc.nextLine());
        }

        Proceso[] procesos = k.crearProcesos(cantidad, rafagas, nombres, quantum);
        k.asignarTamaños(procesos, tamaños);

        while(true){
            clear();
            System.out.println(k.menuMemoria());
            terminal(k);
            String opcion = sc.nextLine();
            if(opcion.equals("s")) return;
            clear();
            System.out.println(k.memoria(opcion, cuadros, procesos, total));
            System.out.println("Ingrese enter para continuar...");
            terminal(k);
            sc.nextLine();
        }
    }
    private static void dispositivos(Kernel k){
    String mensaje = "";
    while(true){
        clear();
        System.out.println(k.tablaDispositivos());
        System.out.println(k.menuDispositivos());
        System.out.println(mensaje);
        terminal(k);
        String opcion = sc.nextLine();
        if(opcion.equals("s")) return;
        if(opcion.matches("[1-4]")){
            clear();
            System.out.println(k.tablaDispositivos());
            System.out.print("Nombre del dispositivo (ej. /dev/disco0): ");
            terminal(k);
            String nombre = sc.nextLine();
            switch(opcion){
                case "1":
                    mensaje = k.abrirDispositivo(nombre);
                    break;
                case "2":
                    System.out.print("Datos a escribir: ");
                    terminal(k);
                    String datos = sc.nextLine();
                    mensaje = k.escribirDispositivo(nombre, datos);
                    break;
                case "3":
                    System.out.println("Leyendo de " + nombre + " (si es el teclado, escribe el texto):");
                    terminal(k);
                    mensaje = k.leerDispositivo(nombre);
                    break;
                case "4":
                    mensaje = k.cerrarDispositivo(nombre);
                    break;
                }
            }else{
                mensaje = "Opción incorrecta...";
            }
        }
    }

    private static void archivos(Kernel k){
        String mensaje = "";
        while(true){
            clear();
            System.out.println(k.mapaDisco());
            System.out.println(k.menuArchivos());
            System.out.println(mensaje);
            terminal(k);
            String opcion = sc.nextLine();
            if(opcion.equals("s")) return;
            switch(opcion){
                case "1":
                    System.out.print("Nombre del archivo: ");
                    terminal(k);
                    mensaje = k.crearArchivo(sc.nextLine());
                    break;
                case "2":
                    System.out.print("Nombre del archivo: ");
                    terminal(k);
                    String nombre = sc.nextLine();
                    System.out.print("Texto a escribir (máx. 160 caracteres): ");
                    terminal(k);
                    mensaje = k.escribirArchivo(nombre, sc.nextLine());
                    break;
                case "3":
                    System.out.print("Nombre del archivo: ");
                    terminal(k);
                    mensaje = k.leerArchivo(sc.nextLine());
                    break;
                case "4":
                    System.out.print("Nombre del archivo: ");
                    terminal(k);
                    mensaje = k.eliminarArchivo(sc.nextLine());
                    break;
                case "5":
                    mensaje = k.listarArchivos();
                    break;
                case "6":
                    mensaje = "Mapa actualizado arriba.";
                    break;
                case "7":
                    System.out.print("Nombre del archivo: ");
                    terminal(k);
                    mensaje = k.ejecutarArchivo(sc.nextLine());
                    break;
                default:
                    mensaje = "Opción incorrecta...";
            }
        }
    }
    
    //es la captura de procesos que antes estaba dentro de iniciado
    private static void capturarProcesos(Kernel k){
        String r = "";
        cantidadProcesos = 0;
        while(!r.equals("n") && !r.equals("N")){
            cantidadProcesos++;
            clear();
            System.out.println("Procesos actuales: " + cantidadProcesos + "\nQuiere crear otro proceso? (s/n)");
            terminal(k);
            r = sc.nextLine();
        }
        nombresProcesos = new String[cantidadProcesos];
        rafagasProcesos = new int[cantidadProcesos];
        for(int i = 0;i<cantidadProcesos;i++){
            clear();
            System.out.print("Digite el nombre del proceso " + (i+1) + ": ");
            terminal(k);
            nombresProcesos[i] = sc.nextLine();
            clear();
            System.out.println("Digite la rafaga del proceso " + (i+1) + ": ");
            terminal(k);
            rafagasProcesos[i] = Integer.parseInt(sc.nextLine());
        }
        clear();
        System.out.println("Digite el quantum: ");
        terminal(k);
        quantumProcesos = Integer.parseInt(sc.nextLine());
        if(quantumProcesos<1) quantumProcesos = 1;
    }

    private static void seguridad(Kernel k){
        String mensaje = "";
        while(true){
            clear();
            System.out.println(k.menuSeguridad());
            System.out.println(mensaje);
            terminal(k);
            String opcion = sc.nextLine();
            if(opcion.equals("s")) return;
            switch(opcion){
                case "1":
                    mensaje = k.tablaPermisos();
                    break;
                case "2":
                    System.out.println("Comandos: chmod, chown, chgrp (ej. sudo chmod 750 notas.txt):");
                    terminal(k);
                    String comando = sc.nextLine();
                    String contra = "";
                    if(k.esSudo(comando)){
                        System.out.print("[sudo] contraseña de " + k.getUsuario() + ": ");
                        contra = sc.nextLine();
                    }
                    mensaje = k.comando(comando, contra);
                    break;
                default:
                    mensaje = "Opción incorrecta...";
            }
        }
    }
}
