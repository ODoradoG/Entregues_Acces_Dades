
package exercicisaccesdades;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Scanner;

public class ExercicisOutput {

    private static int count;
    
    public static void main(String[] args) {
        String file = "text.txt";
        
        File f = new File(file);
        Scanner sc = new Scanner (System.in);

        String input = null;
        int b = 0;
        boolean inici = true;

        try{
            FileOutputStream fos = new FileOutputStream(f);
            FileInputStream fis = new FileInputStream(f);
            do {
                System.out.println("Introdueix el que vulguis (quit per sortir):");
                input = sc.nextLine();
                
                if (!input.equals("quit")) {
                    if (inici) {
                        fos.write((input).getBytes());
                        inici = false;
                    } else {
                        fos.write(("\n" + input).getBytes());
                    }
                    
                }
              
            } while (!input.equals("quit") );

            System.out.println();
            System.out.println("Arxiu creat:");

            while (b != -1) {
                b = fis.read();
                if (b != -1) {
                    System.out.print((char)b);
                }
            }

            fos.close();

        } catch(IOException e) {
            e.printStackTrace();
        }
    }
    
}
