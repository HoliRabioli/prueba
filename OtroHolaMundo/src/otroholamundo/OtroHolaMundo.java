/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package otroholamundo;

import java.util.Scanner;

/**
 *
 * @author usutarde
 */
public class OtroHolaMundo {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
       Scanner sc = new Scanner(System.in);
       int nota=0;
        System.out.println("Escribe la nota que has sacado");
        nota= sc.nextInt();
       if (nota>=5){
           System.out.println("Aprobado");
        }else{
           System.out.println("Suspenso");
       }
        // TODO code plication logic here
    }
    
}
