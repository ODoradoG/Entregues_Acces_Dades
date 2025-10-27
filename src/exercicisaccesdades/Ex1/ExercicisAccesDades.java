
import java.io.File;

public class ExercicisAccesDades {

   
    public static void main(String[] args) {
        
       String ruta = args[0];
       File path = new File(ruta);
       
       File[] files = path.listFiles();
       
       for (File file : files) {

           if (file.isDirectory()) {
               String resultat = "d";
               
               if(file.canRead()){
                   resultat = resultat + "r";
               } else {
                   resultat = resultat + "-";
               }
               
               if(file.canWrite()){
                   resultat = resultat + "w";
               } else {
                   resultat = resultat + "-";
               }
               
               if(file.canExecute()){
                   resultat = resultat + "x";
               } else {
                   resultat = resultat + "-";
               }
               
               resultat = resultat + "  " + file.getName();
               System.out.println(resultat);
               
           } else {
               
               String resultat = "-";
               
               if(file.canRead()){
                   resultat = resultat + "r";
               } else {
                   resultat = resultat + "-";
               }
               
               if(file.canWrite()){
                   resultat = resultat + "w";
               } else {
                   resultat = resultat + "-";
               }
               
               if(file.canExecute()){
                   resultat = resultat + "x";
               } else {
                   resultat = resultat + "-";
               }
               
               resultat = resultat + "  " + file.getName();
               System.out.println(resultat);
           }
       }
    }
    
}
