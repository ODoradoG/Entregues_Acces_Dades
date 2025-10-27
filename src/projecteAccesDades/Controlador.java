
import java.io.*;
import java.util.*;

public class Controlador {

    public static void main(String[] args) {
        Model model = new Model();
        Vista vista = new Vista();

        try {
            User adminExist = model.obtenirUsuari("admin");
            if (adminExist == null) {
                User admin = new User("Administrador", "admin", "admin", true, 0);
                model.escriureUsuari(admin);
            }
        } catch (Exception e) {
        }

        int opcio = vista.mostrarMenuPrincipal();
        boolean logged = false;
        User usuari = null;
        
        if (opcio == 1) {
            String[] loginData = vista.demanaLogin();
            String user = loginData[0];
            String pass = loginData[1];
            int loginResult = model.verificaLogin(user, pass);
            switch (loginResult) {
                case 2:
                    vista.loginCorrecte();
                    logged = true;
                    usuari = obtenirUser(user, pass, model);
                    break;
                case 1:
                    vista.mostraMissatge("Contrasenya incorrecta!");
                    break;
                case 0:
                default:
                    vista.mostraMissatge("Usuari no existeix. Redirigint a registre...");
                    String[] regData = vista.demanaRegister();
                    String name = regData[0];
                    String userReg = regData[1];
                    String passReg = regData[2];
                    if (!model.registrarUsuari(name, userReg, passReg)) {
                        vista.mostraMissatge("Usuari registrat!");
                        logged = true;
                        usuari = obtenirUser(userReg, passReg, model);
                    } else {
                        vista.mostraMissatge("No s'ha pogut registrar l'usuari!");
                    }
                    break;
            }
        } else if (opcio == 2) {
            String[] regData = vista.demanaRegister();
            String name = regData[0];
            String user = regData[1];
            String pass = regData[2];
            if (!model.registrarUsuari(name, user, pass)) {
                vista.mostraMissatge("Usuari registrat!");
                logged = true;
                usuari = obtenirUser(user, pass, model);
            } else {
                vista.mostraMissatge("Ja existeix aquest usuari!");
            }
        }

        while (logged) {
            int op = vista.mostrarMenuPostLogin();
            switch (op) {
                case 1:
                    String[] nova = vista.demanaParaula();
                    try {
                        model.afegirParaula(nova[0], Integer.parseInt(nova[1]));
                        vista.mostraMissatge("Paraula afegida.");
                    } catch (IOException | NumberFormatException e) {
                        vista.mostraMissatge("Error afegint paraula: " + e.getMessage());
                    }
                    break;
                case 2:
                    int num = model.numParaules();
                    List<String> l = new ArrayList<>();
                    for (int i=0;i<num;i++) {
                        Model.RegistreParaula wr = model.llegirParaula(i);
                        if (wr != null) l.add(i + ": " + wr.paraula + " (" + wr.punts + ")");
                    }
                    vista.mostraParaules(l);
                    String[] edit = vista.editParaula();
                    int idx = Integer.parseInt(edit[0]);
                    String novaParaula = edit[1];
                    int punts = Integer.parseInt(edit[2]);
                    if (model.editarParaula(idx, novaParaula, punts)) vista.mostraMissatge("Paraula editada.");
                    else vista.mostraMissatge("No s'ha pogut editar la paraula (índex invàlid).");
                    break;
                case 3:
                    jugar(model, vista, usuari);
                    break;
                case 4:
                    String[] dadesPromocio = vista.usuariPromocionar();
                    String userCanvi = dadesPromocio[0];
                    String userAdmin = dadesPromocio[1];
                    String passAdmin = dadesPromocio[2];
                    int resultat = model.afegirAdmin(userCanvi, userAdmin, passAdmin);
                    switch (resultat) {
                        case 2:
                            vista.mostraMissatge("L'usuari ha estat promocionat a admin.");
                            break;
                        case 1:
                            vista.mostraMissatge("Contrasenya d'admin incorrecta.");
                            break;
                        case 3:
                            vista.mostraMissatge("L'usuari no és admin.");
                            break;
                        case 4:
                            vista.mostraMissatge("L'usuari a promocionar no existeix.");
                            break;
                        case 0:
                        default:
                            vista.mostraMissatge("Error unknown.");
                            break;
                    }
                    break;
                case 5:
                    if (usuari == null || !usuari.esAdmin()) {
                        vista.mostraMissatge("Només un admin pot canviar la configuració.");
                    } else {
                        int nous = vista.demanaIntentsMaxims();
                        if (nous <= 0) {
                            vista.mostraMissatge("Valor no vàlid.");
                        } else {
                            if (model.modificarIntentsMaxims(nous)) vista.mostraMissatge("Configuració actualitzada.");
                            else vista.mostraMissatge("No s'ha pogut guardar la configuració.");
                        }
                    }
                    break;
                case 0:
                default:
                    vista.mostraMissatge("Gràcies per jugar! Fins aviat.");
                    logged = false;
                    break;
            }
        }
    }

    public static User obtenirUser(String userName, String password, Model model) {
        User u = model.obtenirUsuari(userName);
        if (u == null) return null;
        if (!u.getContrasenya().equals(password)) return null;
        return u;
    }

    public static void jugar(Model model, Vista vista, User usuari) {
        Model.RegistreParaula wr = model.paraulaAleatoria();
        if (wr == null) {
            vista.mostraMissatge("No hi ha paraules per jugar!");
            return;
        }
        String paraula = wr.paraula;
        int puntsGuanyar = wr.punts;

    Model.Configuracio cfg = model.llegirConfig();
    int intents = cfg != null ? cfg.intentsMaxims : 7;

        char[] estat = new char[paraula.length()];
        for (int i = 0; i < estat.length; i++) estat[i] = '_';
        int errors = 0;
    Set<Character> usades = new HashSet<>();
        while (intents > 0 && new String(estat).contains("_")) {
            vista.mostrarPenjat(errors);
            vista.mostraEstatJoc(estat, intents, usades);
            char lletra = vista.demanaLletra(usades);
            boolean encert = false;
            for (int i = 0; i < paraula.length(); i++) {
                if (Character.toLowerCase(paraula.charAt(i)) == Character.toLowerCase(lletra)) {
                    estat[i] = paraula.charAt(i);
                    encert = true;
                }
            }
            if (!encert) {
                intents--;
                errors++;
            }
        }
        vista.mostrarPenjat(errors);
        if (new String(estat).contains("_")) {
            vista.mostraMissatge("Has perdut! La paraula era: " + paraula);
            model.actualitzarPuntsUsuari(usuari.getUsuari(), -5);
        } else {
            vista.mostraMissatge("Has guanyat! Has obtingut " + puntsGuanyar + " punts.");
            model.actualitzarPuntsUsuari(usuari.getUsuari(), puntsGuanyar);
        }
    }

}