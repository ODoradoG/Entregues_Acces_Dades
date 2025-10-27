
import java.io.*;
import java.util.Scanner;

public class Exercici41OriolDorado {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Introdueix el nom d'usuari: ");
        String nomUser = sc.nextLine();
        System.out.print("Introdueix la contrasenya: ");
        String pass = sc.nextLine();

        String fileName = nomUser + ".usr";
        File f = new File(fileName);

        try {
            if (f.exists()) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
                    User u = (User) ois.readObject();
                    if (u.pass.equals(pass)) {
                        System.out.println("Accés correcte al sistema");
                    } else {
                        System.out.println("Accés no concedit: La contrasenya no és correcta");
                    }
                }
            } else {
                System.out.println("No s’ha trobat l’usuari, vols registrar-te?");
                System.out.println("1. Sí");
                System.out.println("2. No");
                int resposta = sc.nextInt();
                sc.nextLine();
                if (resposta == 1) {
                    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(f))) {
                        User usr = new User(nomUser, pass);
                        oos.writeObject(usr);
                        System.out.println("Usuari registrat correctament!");
                    }
                } else if (resposta == 2) {
                    System.out.println("Sortint del programa...");
                } else {
                    System.out.println("Opció incorrecta.");
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static class User implements Serializable {
        private static final long serialVersionUID = 1L;
        String nom;
        String pass;

        public User(String nom, String pass) {
            this.nom = nom;
            this.pass = pass;
        }
    }
}
