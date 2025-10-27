
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Scanner;

public class bin_ex2_OriolDorado {

    public static void main(String[] args) {
        String fitxer = "codisSecrets.bin";
        File f = new File(fitxer);

        Scanner sc = new Scanner(System.in);
        System.out.print("Introdueix el codi a buscar: ");
        int codiInput = sc.nextInt();

        boolean trobat = false;

        try {
            DataInputStream dis = new DataInputStream(new FileInputStream(f));

            while (dis.available() > 0 && trobat == false) { 
                int codi = dis.readInt();

                StringBuilder secret = new StringBuilder();
                for (int j = 0; j < 3; j++) {
                    char c = dis.readChar();
                    secret.append(c);
                }

                if (codi == codiInput) {
                    System.out.println("Secret: " + secret);
                    trobat = true;
                }
            }

            dis.close();

            if (!trobat) {
                System.out.println("Codi no trobat");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
