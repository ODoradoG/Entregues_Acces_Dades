
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.RandomAccessFile;
import java.time.LocalDate;
import java.util.Scanner;

public class Examenuf1_OriolDorado {
    public static void main(String[] args) throws FileNotFoundException {
        
        boolean correcte = false, trobat = false, userTrobat = false;

        Scanner sc = new Scanner(System.in);

        // Exercici 1
        while (correcte == false){
            System.out.println("Introdueix el nom d'usuari: ");
            String user = sc.next();

            System.out.println("Introdueix la contrasenya: ");
            String pass = sc.next();

            try {
                BufferedReader br = new BufferedReader(new FileReader("users.txt"));
                String linia;
                while((linia = br.readLine()) != null && (trobat == false) && (userTrobat = false)) {
                    String[] parts = linia.split("#");
                    String userComprovar = parts[0];
                    String passComprovar = parts[1];

                    if (userComprovar.equals(user)) {
                        if (pass.equals(passComprovar)) {
                            System.out.println("Login correcte!");
                            correcte = true;
                            userTrobat = true;

                        } else {
                            System.out.println("Login incorrecte!");
                            userTrobat = true;
                        }
                    }
                }
                if (userTrobat == false) {
                    try {
                        BufferedWriter bw = new BufferedWriter( new FileWriter("users.txt", true));
                        bw.write(user+"#"+pass);
                        bw.flush();
                        System.out.println("Usuari creat!");
                        correcte = true;
                        userTrobat = false;
                    } catch (Exception e) {
                        System.out.println("Error al crear l'usuari!");
                    }
                    
                } else {
                    userTrobat = false;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            
        }

        //Exercici 2

        try {
            int id = 0;
            RandomAccessFile raf = new RandomAccessFile("shop.bin", "rw");
            int nombreProductes = (int) (raf.length() / 38);
            System.out.println("#Nombre de productes: " + nombreProductes + "#");
            System.out.println("--------------------------");
            while(raf.getFilePointer() != raf.length()) {
                raf.seek(id * 38);
                int codi = raf.readInt();
                StringBuilder b = new StringBuilder();
                char ch = '';
                for (int i = 0; i < 30; i++) {
                    ch = raf.readChar();
                    if (ch != '\0') {
                        b.append(ch);
                    }
                }
                String nom = b.toString().trim();
                float preu = raf.readFloat();
                
                System.out.println("Id: " + id);
                System.out.println("Codi: " + codi);
                System.out.println("Nom: " + nom);
                System.out.println("Preu: " + preu);
                System.out.println("--------------------------");
                id++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        //Exercici 3
        System.out.println("Introdueix l'id del producte a modificar: ");
        int id = sc.nextInt();
        try {
            RandomAccessFile raf = new RandomAccessFile("shop.bin", "rw");
            raf.seek(id * 38);
            int codi = raf.readInt();
            StringBuilder b = new StringBuilder();
            char ch = '';
            for (int i = 0; i < 30; i++) {
                ch = raf.readChar();
                if (ch != '\0') {
                    b.append(ch);
                }
            }
            String nom = b.toString().trim();
            float preu = raf.readFloat();
            
            System.out.println("Codi: " + codi);
            System.out.println("Nom: " + nom);
            System.out.println("Preu: " + preu);

            System.out.println("Quina dada vols modificar?");
            System.out.println("    1. Nom");
            System.out.println("    2. Preu");
            int opcio = sc.nextInt();

            switch (opcio){
                case 1:
                String nouNom = sc.next();
                    raf.seek((id * 38) + 4);
                    
                    StringBuilder wBuilder = new StringBuilder(30);
                    wBuilder.append(nouNom);
                    raf.writeChars(wBuilder.toString());

                    raf.seek(id * 38);
                    codi = raf.readInt();
                    StringBuilder sb = new StringBuilder();
                    ch = '';
                    for (int i = 0; i < 30; i++) {
                        ch = raf.readChar();
                        if (ch != '\0') {
                            sb.append(ch);
                        }
                    }
                    nom = sb.toString().trim();
                    preu = raf.readFloat();
                    
                    System.out.println("Codi: " + codi);
                    System.out.println("Nom: " + nom);
                    System.out.println("Preu: " + preu);

                    guardarModi(codi);
                break;

                case 2:
                    float nouPreu = sc.nextFloat();
                    raf.seek((id * 38) + 34);
                    raf.writeFloat(nouPreu);

                    raf.seek(id * 38);
                    codi = raf.readInt();
                    StringBuilder sbr = new StringBuilder();
                    ch = '';
                    for (int i = 0; i < 30; i++) {
                        ch = raf.readChar();
                        if (ch != '\0') {
                            sbr.append(ch);
                        }
                    }
                    nom = sbr.toString().trim();
                    preu = raf.readFloat();
                    
                    System.out.println("Codi: " + codi);
                    System.out.println("Nom: " + nom);
                    System.out.println("Preu: " + preu);

                    guardarModi(codi);
                break;

                default:
                    System.out.println("Opcio incorrecte!");
                break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        

    }
    
    //Exercici 4
        private static void guardarModi(int codi) {
            try {
                DataOutputStream dos = new DataOutputStream(new FileOutputStream("log.bin", true));
                LocalDate today = LocalDate.now();
                String data = today.toString();
                dos.writeChars(data);
                dos.writeInt(codi);
                dos.flush();
                dos.close();

                DataInputStream dis = new DataInputStream(new FileInputStream("log.bin"));
                String linia;
                System.out.println("Historial de modificacions: ");
                while ((linia = dis.readLine()) != null) {
                    System.out.println(linia);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
}
