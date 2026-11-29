package com.example.arriendos_fusa.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL ="";
    private static final String USUARIO ="";
    private static final String CLAVE="";


    private ConexionBD(){
    }



    public static Connection getConnectio() throws  SQLException{
        return DriverManager.getConnection(URL,USUARIO,CLAVE);
    }




}
