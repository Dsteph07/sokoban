/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modele;


import java.awt.Point;
import java.util.HashMap;
import java.util.Observable;
import java.io.*;
import java.util.Scanner;
import java.util.Stack;
import java.util.Arrays;

import modele.Couleur;


public class Jeu extends Observable {

    public static final int SIZE_X =10;
    public static final int SIZE_Y = 10;

    private int nbCible=0;
    private int nbPorte=0;
    private int nbBouton=0;
    private int nbEntite=0;
    private int nbDeplacement=0;

    public String fichier;

    private Cible[] tabCible= new Cible[10];
    private Porte[] tabPorte=new Porte[10];
    private Bouton[] tabBouton=new Bouton[10];
    private Entite tabEntite[]=new Entite[10];

    private Portal tabPortal[]=new Portal[2];
    private Heros tabHeros[]= new Heros[2];


    private int niveau;
    public Heros heros;

    private HashMap<Case, Point> map = new HashMap<Case, Point>(); // permet de récupérer la position d'une case à partir de sa référence
    public Case[][] grilleEntites = new Case[SIZE_X][SIZE_Y]; // permet de récupérer une case à partir de ses coordonnées

    private Case[][] grillePrec =  new Case[SIZE_X][SIZE_Y];

    public Jeu() {
        niveau=1;
        chargerNiveauTxt("niveau"+niveau+".txt");
    }


    public Case[][] getGrille() {
        return grilleEntites;
    }

    public Heros getHeros() {
        return heros;
    }


    public void deplacerHeros(Direction d, int i) {
        if(i==1){
            heros=tabHeros[0];
        }else heros=tabHeros[1];
        viderDirectionPrec();
        boolean t=heros.avancerDirectionChoisie(d);
        if(t){
            nbDeplacement++;
        }
        verifierPorte();
        setChanged();
        notifyObservers();
        if(partieTermine()){
            modifierMeilleurScore(nbDeplacement);
            //afficherMeilleurScore();
            niveauSuivant();
        }
    }

    public boolean sortTableauScore(int nouveau, int tab[]){
        boolean t=false;
        int joker1=nouveau;
        int joker2=-1;
        for(int i=0; i<5; i++){
            if(joker1<tab[i]){
                joker2=tab[i];
                tab[i]=joker1;
                joker1=joker2;
                t=true;
            }
        }
        return t;
    }

    public void reecrireFichier(int[] meilleursScores) {
        try {
            // Ouvrir le fichier en écriture
            FileWriter writer = new FileWriter("meilleurScore/meilleurScore"+niveau+".txt");

            // Écrire les 5 meilleurs scores dans le fichier
            for (int i = 0; i < meilleursScores.length; i++) {
                if(meilleursScores[i]!=404){
                    writer.write((i + 1) + ": " + meilleursScores[i] + "\n");
                }else break;
            }

            writer.close();
            System.out.println("Le fichier scores.txt a été mis à jour avec succès !");
        } catch (IOException e) {
            System.out.println("Une erreur s'est produite lors de l'écriture du fichier : " + e.getMessage());
        }
    }

    public void modifierMeilleurScore(int nouveauScore) {
        try {
            // Ouvrir le fichier en lecture
            File file = new File("meilleurScore/meilleurScore"+niveau+".txt");
            Scanner scanner = new Scanner(file);
            int rank=-1;
            int[] scores = new int[5];
            int i = 0;

            // Lire les scores existants dans le fichier
            while (scanner.hasNextLine() && i < 5) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    scores[i] = Integer.parseInt(line.substring(line.indexOf(":") + 1).trim());
                    i++;
                }
            }
            scanner.close();
            for(int s=0; s<5;s++){
                if(scores[s]==0)scores[s]=404;
            }

            // Vérifier si le nouveau score est parmi les 5 meilleurs

            boolean isHighScore = sortTableauScore(nouveauScore, scores);




            // Si le nouveau score est un des 5 meilleurs, le rajouter
            if (isHighScore) {
                reecrireFichier(scores);
                System.out.println("Bravo votre score est dans le top 5 !");
            } else {
                System.out.println("Le score n'est pas suffisamment élevé pour entrer dans le top 5.");
            }
        } catch (IOException e) {
            System.out.println("Une erreur s'est produite lors de la lecture ou de l'écriture du fichier : " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Le fichier de scores est mal formaté : " + e.getMessage());
        }
    }

    public void afficherMeilleurScore(){
        File file = new File("meilleurScore/meilleurScore"+niveau+".txt");
        try {
            Scanner scanner = new Scanner(file);
            int rank = 1;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                // Assurez-vous que la ligne n'est pas vide
                if (!line.trim().isEmpty()) {
                    // Extraire le score de chaque ligne en supprimant le numéro de rang
                    String score = line.substring(line.indexOf(":") + 1).trim();
                    // Afficher le score et son rang
                    System.out.println("Rank " + rank + ": " + score);
                    rank++;
                }
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("Le fichier n'a pas été trouvé : " + e.getMessage());
        }
    }

    public void afficherFichierScore(){
        File file = new File("meilleurScore/meilleurScore"+niveau+".txt");
        try {
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                // Assurez-vous que la ligne n'est pas vide
                if (!line.trim().isEmpty()) {
                    // Traitement de chaque ligne pour extraire le score
                    // Vous pouvez stocker les scores dans une structure de données appropriée ici
                    System.out.println("Score: " + line);
                }
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("Le fichier n'a pas été trouvé : " + e.getMessage());
        }
    }
    public int getNiveau(){
        return niveau;
    }

    public Direction directionOppose(Direction d){
        if(d==Direction.haut)return (Direction.bas);
        if(d==Direction.bas)return(Direction.haut);
        if(d==Direction.gauche)return(Direction.droite);
        else return(Direction.gauche);
    }
    public void undo() {
        for(int i=0; i<nbEntite;i++){
            if(tabEntite[i].getDirectionPrec()!=null){
                Direction d=tabEntite[i].getDirectionPrec();
                boolean move=tabEntite[i].avancerDirectionChoisie(tabEntite[i].getDirectionPrec());
                if(move==true){
                    tabEntite[i].setDirectionSuiv(tabEntite[i].getDirectionPrec());
                    tabEntite[i].setDirectionPrec(null);
                }
                else tabEntite[i].setDirectionPrec(d);
            }
        }
        for(int i=0; i<nbEntite;i++){

            if(tabEntite[i].getDirectionPrec()!=null){
                boolean move=tabEntite[i].avancerDirectionChoisie(tabEntite[i].getDirectionPrec());
                if(move==true){
                    tabEntite[i].setDirectionSuiv(tabEntite[i].getDirectionPrec());
                    tabEntite[i].setDirectionPrec(null);
                }
            }
        }
        verifierPorte();
        setChanged();
        notifyObservers();
    }

    public void redo() {
        for (int i = 0; i < nbEntite; i++) {
            if (tabEntite[i].getDirectionSuiv() != null) {
                Direction d = tabEntite[i].getDirectionSuiv();
                boolean move = tabEntite[i].avancerDirectionChoisie(tabEntite[i].getDirectionSuiv());
                if (move == true) {
                    tabEntite[i].setDirectionPrec(directionOppose(tabEntite[i].getDirectionSuiv()));
                    tabEntite[i].setDirectionSuiv(null);
                } //else tabEntite[i].setDirectionPrec(d);
            }
        }
        for (int i = 0; i < nbEntite; i++) {

            if (tabEntite[i].getDirectionSuiv() != null) {
                boolean move = tabEntite[i].avancerDirectionChoisie(tabEntite[i].getDirectionSuiv());
                if (move == true) {
                    tabEntite[i].setDirectionPrec(directionOppose(tabEntite[i].getDirectionSuiv()));
                    tabEntite[i].setDirectionSuiv(null);
                }
            }
        }
        verifierPorte();
        setChanged();
        notifyObservers();
    }




    public void niveauSuivant(){
        System.out.println("la partie est termine");
        niveau++;
        chargerNiveauTxt("niveau"+niveau+".txt");
    }

    public void verifierPorte(){
        if(unBoutonEstAppuye()){
            ouvrirFermerPorte(true);
        }else ouvrirFermerPorte(false);
    }


    /*private void initialisationNiveau() {


        // murs extérieurs horizontaux
        for (int x = 0; x < SIZE_X; x++) {
            addCase(new Mur(this), x, 0);
            addCase(new Mur(this), x, this.SIZE_Y - 1);
        }

        // murs extérieurs verticaux
        for (int y = 0; y < SIZE_Y; y++) {
            addCase(new Mur(this), 0, y);
            addCase(new Mur(this), this.SIZE_X - 1, y);
        }
        for (int x = 1; x < SIZE_X - 1; x++) {
            for (int y = 1; y < SIZE_Y - 1; y++) {
                addCase(new Vide(this), x, y);
            }

        }

        heros = new Heros(this, grilleEntites[3][3]);
        Bloc b = new Bloc(this, grilleEntites[3][2], Couleur.ROUGE);
        Bloc c = new Bloc(this, grilleEntites[4][3], Couleur.ROUGE);
        Bloc d = new Bloc(this, grilleEntites[2][3], Couleur.ROUGE);
        Bloc e = new Bloc(this, grilleEntites[3][4], Couleur.ROUGE);
        addCase(new Cible(this, Couleur.ROUGE), 1, 3);
        addCase(new Cible(this, Couleur.ROUGE), 3, 1);
        addCase(new Cible(this, Couleur.ROUGE), 5, 3);
        addCase(new Cible(this, Couleur.ROUGE), 3, 5);
    }*/

    private Case addCase(Case e, int x, int y) {
        grilleEntites[x][y] = e;
        map.put(e, new Point(x, y));
        return e;
    }

    /*public void teleporterEntite(Entite entite, Case cible) {
        // Get the coordinates of the target case
        Point positionCible = map.get(cible);

        // Check if the target case is valid and unoccupied
        if (contenuDansGrille(positionCible) && cible.peutEtreParcouru()) {
            // Move the entity to the target case
            entite.getCase().setEntite(null);
            cible.entrerSurLaCase(entite);

            // Additional actions if needed
            // For example, update the entity's position attribute
            entite.setCase(cible);

            // Notify observers about the change in game state
            setChanged();
            notifyObservers();
        } else {
            // Handle teleportation failure (e.g., target case is invalid or occupied)
            System.out.println("Teleportation failed: Target case is invalid or occupied.");
        }
    }*/


    /**
     * Si le déplacement de l'entité est autorisé (pas de mur ou autre entité), il est réalisé
     * Sinon, rien n'est fait.
     */
    public boolean deplacerEntite(Entite e, Direction d) {
        boolean retour = true;

        if(d==Direction.haut)e.setDirectionPrec(Direction.bas);
        if(d==Direction.bas)e.setDirectionPrec(Direction.haut);
        if(d==Direction.gauche)e.setDirectionPrec(Direction.droite);
        if(d==Direction.droite)e.setDirectionPrec(Direction.gauche);



        Point pCourant = map.get(e.getCase());
        Point pCible = calculerPointCible(pCourant, d);

        if (contenuDansGrille(pCible)) {
            Entite eCible = caseALaPosition(pCible).getEntite();
            if (eCible != null) {
                eCible.pousser(d);
            }

            // si la case est libérée
            if (caseALaPosition(pCible).peutEtreParcouru()) {

                e.getCase().quitterLaCase();
                caseALaPosition(pCible).entrerSurLaCase(e);
                if(caseALaPosition(pCible) instanceof Glace){
                    Point pApresGlace=calculerPointCible(pCible,d);
                    if(!(caseALaPosition(pApresGlace).e instanceof Bloc)){
                        deplacerEntite(e,d);
                    }
                }
            } else {
                retour = false;
            }

        } else {
            retour = false;
        }

        return retour;
    }


    private Point calculerPointCible(Point pCourant, Direction d) {
        Point pCible = null;

        switch (d) {
            case haut:
                pCible = new Point(pCourant.x, pCourant.y - 1);
                break;
            case bas:
                pCible = new Point(pCourant.x, pCourant.y + 1);
                break;
            case gauche:
                pCible = new Point(pCourant.x - 1, pCourant.y);
                break;
            case droite:
                pCible = new Point(pCourant.x + 1, pCourant.y);
                break;

        }

        return pCible;
    }


    /**
     * Indique si p est contenu dans la grille
     */
    private boolean contenuDansGrille(Point p) {
        return p.x >= 0 && p.x < SIZE_X && p.y >= 0 && p.y < SIZE_Y;
    }

    private Case caseALaPosition(Point p) {
        Case retour = null;

        if (contenuDansGrille(p)) {
            retour = grilleEntites[p.x][p.y];
        }

        return retour;
    }
    public boolean unBoutonEstAppuye(){
        for(int i=0; i<nbBouton;i++){
            if(((Bouton)tabBouton[i]).getAppuye()==true)return true;
        }
        return false;
    }
    public void ouvrirFermerPorte(boolean b){
        for(int i=0; i<nbPorte;i++)
            tabPorte[i].setOuverte(b);
    }

    public void viderGrille(){
        for(int i=0; i<SIZE_X;i++){
            for(int j=0; j<SIZE_Y;j++){
                grilleEntites[i][j]=addCase(new Vide(this), i,j );
            }
        }
    }
    public void viderCible(){
        for(int i=0;i<nbCible;i++){
            tabCible[i]=null;
        }
        nbCible=0;
    }

    public void viderPorte(){
        for(int i=0; i< nbPorte;i++){
            tabPorte[i]=null;
        }
        nbPorte=0;
    }
    public void viderBouton(){
        for(int i=0; i< nbBouton;i++){
            tabBouton[i]=null;
        }
        nbBouton=0;
    }

    public void viderDirectionPrec(){
        for(int i=0; i<nbEntite;i++){
            tabEntite[i].setDirectionPrec(null);
        }
    }

    public void viderEntite(){
        for(int i=0; i<nbEntite;i++){
            tabEntite[i]=null;
        }
        nbEntite=0;
    }
    public void viderHero(){
        tabHeros[0]=null;
        tabHeros[1]=null;
    }



    public void viderJeu(){
        viderEntite();
        viderCible();
        viderPorte();
        viderBouton();
        nbDeplacement=0;
        viderGrille();
    }

    public String chargerNiveauTxt(String niveau) {
        this.niveau= (int) niveau.charAt(6)-'0';
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        viderJeu();
        File file = new File("niveaux/"+niveau);
        BufferedReader br;
        try {
            br = new BufferedReader(new FileReader(file));
            String st;
            int charCode;
            int ligne=0;
            int colonne=0;
            while ((charCode = br.read()) != -1) {
                char character = (char) charCode;
                if(character=='\n'){
                    colonne++;
                    ligne=0;
                }else{
                    if(character=='#'){
                        addCase(new Mur(this), ligne, colonne);
                        ligne++;
                    }else if(character=='h'){
                        addCase(new Vide(this), ligne, colonne);
                        Heros heros = new Heros(this, grilleEntites[ligne][colonne],1);
                        tabEntite[nbEntite]=heros;
                        this.heros=heros;
                        tabHeros[0]=heros;
                        nbEntite++;
                        ligne++;
                    }else if(character=='H'){
                        addCase(new Vide(this), ligne, colonne);
                        Heros heros = new Heros(this, grilleEntites[ligne][colonne],2);
                        tabEntite[nbEntite]=heros;
                        tabHeros[1]=heros;
                        nbEntite++;
                        ligne++;
                    }else if(character=='1'){
                         Cible c= (Cible) addCase(new Cible(this, Couleur.ROUGE), ligne, colonne);
                        tabCible[nbCible]= c;
                        nbCible++;
                        ligne++;
                    }else if(character=='2'){
                        Cible c= (Cible) addCase(new Cible(this, Couleur.BLEU), ligne, colonne);
                        tabCible[nbCible]= c;
                        nbCible++;
                        ligne++;
                    }else if(character=='3'){
                        Cible c= (Cible) addCase(new Cible(this, Couleur.JAUNE), ligne, colonne);
                        tabCible[nbCible]= c;
                        nbCible++;
                        ligne++;
                    }else if(character=='4'){
                        Cible c= (Cible) addCase(new Cible(this, Couleur.VERT), ligne, colonne);
                        tabCible[nbCible]= c;
                        nbCible++;
                        ligne++;
                    }else if(character=='p'){
                        Porte p= (Porte) addCase(new Porte(this), ligne, colonne);
                        tabPorte[nbPorte]=p;
                        nbPorte++;
                        ligne++;
                    }else if(character=='o'){
                        Bouton b= (Bouton) addCase(new Bouton(this), ligne, colonne);
                        tabBouton[nbBouton]=b;
                        nbBouton++;
                        ligne++;
                    }else if(character=='n'){
                        addCase(new Vide(this), ligne, colonne);
                        new Bloc(this, grilleEntites[ligne][colonne], Couleur.STANDARD);
                        ligne++;
                    }else if(character=='a'){
                        addCase(new Vide(this), ligne, colonne);
                        Bloc bloc=new Bloc(this, grilleEntites[ligne][colonne], Couleur.ROUGE);
                        tabEntite[nbEntite]=bloc;
                        nbEntite++;
                        ligne++;
                    }else if(character=='b'){
                        addCase(new Vide(this), ligne, colonne);
                        Bloc bloc=new Bloc(this, grilleEntites[ligne][colonne], Couleur.BLEU);
                        tabEntite[nbEntite]=bloc;
                        nbEntite++;
                        ligne++;
                    }else if(character=='c'){
                        addCase(new Vide(this), ligne, colonne);
                        Bloc bloc=new Bloc(this, grilleEntites[ligne][colonne], Couleur.JAUNE);
                        tabEntite[nbEntite]=bloc;
                        nbEntite++;
                        ligne++;
                    }else if(character=='d'){
                        addCase(new Vide(this), ligne, colonne);
                        Bloc bloc=new Bloc(this, grilleEntites[ligne][colonne], Couleur.VERT);
                        tabEntite[nbEntite]=bloc;
                        nbEntite++;
                        ligne++;
                    }else if(character==' '){
                        addCase(new Vide(this), ligne, colonne);
                        ligne++;
                    }
                    else if(character=='g'){
                        addCase(new Glace(this), ligne, colonne);
                        ligne++;
                    }else if(character=='P'){
                        Portal p=(Portal) addCase(new Portal(this), ligne, colonne);
                        tabPortal[0]=p;
                        ligne++;
                    }else if(character=='z'){
                        Portal p=(Portal) addCase(new Portal(this), ligne, colonne);
                        tabPortal[1]=p;
                        ligne++;
                    }
                }
            }
            if(tabPortal[0]!=null){
                tabPortal[0].setJumeau(tabPortal[1]);
                tabPortal[1].setJumeau(tabPortal[0]);
            }

            setChanged(); // Notify observers about the change in game state
            notifyObservers();
            return null;
        } catch (IOException e) {
            // Handle file not found exception
            System.err.println("File not found or could not be read: " + e.getMessage());
            return null;
        }

    }

    public boolean partieTermine(){
        for(int i=0; i<nbCible; i++){
            if (tabCible[i].estSatisfait()==false)return false;
        }
        return true;
    }
}

