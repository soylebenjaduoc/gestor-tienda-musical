package com.example.arriendos_fusa.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL ="jdbc:mysql://localhost:3306/arriendos_fusa";
    private static final String USUARIO ="root";
    private static final String CLAVE="";


    private ConexionBD(){
    }



    public static Connection getConnectio() throws  SQLException{
        return DriverManager.getConnection(URL,USUARIO,CLAVE);
    }




}
