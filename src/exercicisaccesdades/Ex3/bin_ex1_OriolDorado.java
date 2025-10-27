
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Random;

public class bin_ex1_OriolDorado {

    public static void main(String[] args) {
        String fitxer = "codisSecrets.bin";
        File f = new File(fitxer);

        int numAnterior;
        Random rand = new Random();

        try {
            DataOutputStream dos = new DataOutputStream(new FileOutputStream(f));

            numAnterior = rand.nextInt(3) + 1;
            for (int i = 0; i < 10; i++) {
                dos.writeInt(numAnterior);

                StringBuilder secret = new StringBuilder();
                for (int j = 0; j < 3; j++) {
                    char c = (char) ('a' + rand.nextInt(26));
                    secret.append(c);
                }
                dos.writeChars(secret.toString());

                numAnterior = numAnterior + rand.nextInt(3) + 1;
            }
            dos.close();

            System.out.println("Contingut del fitxer: ");

            DataInputStream dis = new DataInputStream(new FileInputStream(f));
            for (int i = 0; i < 10; i++) {
                int codi = dis.readInt();
                StringBuilder secret = new StringBuilder();
                for (int j = 0; j < 3; j++) {
                    char c = dis.readChar();
                    secret.append(c);
                }
                System.out.println(codi + ": " + secret);
            }
            dis.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
