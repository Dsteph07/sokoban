package VueControleur;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Observable;
import java.util.Observer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.*;


import modele.*;


/** Cette classe a deux fonctions :
 *  (1) Vue : proposer une représentation graphique de l'application (cases graphiques, etc.)
 *  (2) Controleur : écouter les évènements clavier et déclencher le traitement adapté sur le modèle (flèches direction Pacman, etc.))
 *
 */
public class VueControleur extends JFrame implements Observer {
    private Jeu jeu; // référence sur une classe de modèle : permet d'accéder aux données du modèle pour le rafraichissement, permet de communiquer les actions clavier (ou souris)

    private int sizeX; // taille de la grille affichée
    private int sizeY;

    // icones affichées dans la grille
    private ImageIcon icoHero;
    private ImageIcon icoHero2;
    private ImageIcon icoVide;
    private ImageIcon icoMur;
    private ImageIcon icoBloc;
    private ImageIcon icoCible;
    private ImageIcon icoBlocRouge;
    private ImageIcon icoBlocBleu;
    private ImageIcon icoBlocJaune;
    private ImageIcon icoBlocVert;
    private ImageIcon icoCibleRouge;
    private ImageIcon icoCibleBleu;
    private ImageIcon icoCibleJaune;
    private ImageIcon icoCibleVert;
    private ImageIcon icoBouton;
    private ImageIcon icoPorte;
    private ImageIcon icoPorteOuverte;
    private ImageIcon icoGlace;
    private ImageIcon icoPortal;

    private JLabel[][] tabJLabel; // cases graphique (au moment du rafraichissement, chaque case va être associée à une icône, suivant ce qui est présent dans le modèle)


    public VueControleur(Jeu _jeu) {
        sizeX = jeu.SIZE_X;
        sizeY = _jeu.SIZE_Y;
        jeu = _jeu;

        chargerLesIcones();
        placerLesComposantsGraphiques();
        ajouterEcouteurClavier();
        afficherMenu();

        jeu.addObserver(this);

        mettreAJourAffichage();

    }

    private void ajouterEcouteurClavier() {
        addKeyListener(new KeyAdapter() { // new KeyAdapter() { ... } est une instance de classe anonyme, il s'agit d'un objet qui correspond au controleur dans MVC
            @Override
            public void keyPressed(KeyEvent e) {
                switch(e.getKeyCode()) {  // on regarde quelle touche a été pressée

                    case KeyEvent.VK_LEFT : jeu.deplacerHeros(Direction.gauche,1); break;
                    case KeyEvent.VK_RIGHT : jeu.deplacerHeros(Direction.droite,1); break;
                    case KeyEvent.VK_DOWN : jeu.deplacerHeros(Direction.bas,1); break;
                    case KeyEvent.VK_UP : jeu.deplacerHeros(Direction.haut,1); break;
                    case KeyEvent.VK_Q : jeu.deplacerHeros(Direction.gauche,2); break;
                    case KeyEvent.VK_D : jeu.deplacerHeros(Direction.droite,2); break;
                    case KeyEvent.VK_S : jeu.deplacerHeros(Direction.bas,2); break;
                    case KeyEvent.VK_Z : jeu.deplacerHeros(Direction.haut,2); break;



                }
            }
        });
    }


    private void chargerLesIcones() {
        icoHero = chargerIcone("Images/hero1.png");
        icoHero2 = chargerIcone("Images/hero2.png");
        icoVide = chargerIcone("Images/Vide.png");
        icoMur = chargerIcone("Images/Mur.png");
        icoBloc = chargerIcone("Images/bloc.png");
        icoBlocRouge = chargerIcone("Images/blocRouge.png");
        icoCibleRouge = chargerIcone("Images/cibleRouge.png");
        icoBlocBleu = chargerIcone("Images/blocBleu.png");
        icoCibleBleu = chargerIcone("Images/cibleBleu.png");
        icoBlocJaune = chargerIcone("Images/blocJaune.png");
        icoCibleJaune = chargerIcone("Images/cibleJaune.png");
        icoBlocVert = chargerIcone("Images/blocVert.png");
        icoCibleVert = chargerIcone("Images/cibleVert.png");
        icoBouton= chargerIcone("Images/bouton.png");
        icoPorte=chargerIcone("Images/porte.png");
        icoPorteOuverte=chargerIcone("Images/porteOuverte.png");
        icoGlace=chargerIcone("Images/glace.png");
        icoPortal=chargerIcone("Images/portal.png");
    }

    private ImageIcon chargerIcone(String urlIcone) {
        BufferedImage image = null;

        try {
            image = ImageIO.read(new File(urlIcone));
        } catch (IOException ex) {
            Logger.getLogger(VueControleur.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }

        return new ImageIcon(image);
    }

    private void placerLesComposantsGraphiques() {
        setTitle("Sokoban");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // permet de terminer l'application à la fermeture de la fenêtre

        JComponent grilleJLabels = new JPanel(new GridLayout(sizeY, sizeX)); // grilleJLabels va contenir les cases graphiques et les positionner sous la forme d'une grille

        tabJLabel = new JLabel[sizeX][sizeY];

        for (int y = 0; y < sizeY; y++) {
            for (int x = 0; x < sizeX; x++) {
                JLabel jlab = new JLabel();
                tabJLabel[x][y] = jlab; // on conserve les cases graphiques dans tabJLabel pour avoir un accès pratique à celles-ci (voir mettreAJourAffichage() )
                grilleJLabels.add(jlab);
            }
        }
        add(grilleJLabels);
    }

    
    /**
     * Il y a une grille du côté du modèle ( jeu.getGrille() ) et une grille du côté de la vue (tabJLabel)
     */
    private void mettreAJourAffichage() {
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {

                Case c = jeu.getGrille()[x][y];

                if (c != null) {

                    Entite e = c.getEntite();

                    if (e!= null) {
                        if (c.getEntite() instanceof Heros)   {
                            if(((Heros) c.getEntite()).getNum()==1) {
                                tabJLabel[x][y].setIcon(icoHero);
                            }
                            else tabJLabel[x][y].setIcon(icoHero2);
                        } else if (c.getEntite() instanceof Bloc) {
                            if(((Bloc) e).getCouleur()==Couleur.ROUGE){
                                tabJLabel[x][y].setIcon(icoBlocRouge);
                            }else if(((Bloc) e).getCouleur()==Couleur.BLEU){
                                tabJLabel[x][y].setIcon(icoBlocBleu);
                            }else if(((Bloc) e).getCouleur()==Couleur.JAUNE){
                                tabJLabel[x][y].setIcon(icoBlocJaune);
                            }else if(((Bloc) e).getCouleur()==Couleur.VERT){
                                tabJLabel[x][y].setIcon(icoBlocVert);
                            }else{
                                tabJLabel[x][y].setIcon(icoBloc);
                            }

                        }
                    } else {
                        if (jeu.getGrille()[x][y] instanceof Mur) {
                            tabJLabel[x][y].setIcon(icoMur);
                        }else if (jeu.getGrille()[x][y] instanceof Cible) {
                            if(((Cible) jeu.getGrille()[x][y]).getCouleur()==Couleur.ROUGE){
                                tabJLabel[x][y].setIcon(icoCibleRouge);
                            }else if(((Cible) jeu.getGrille()[x][y]).getCouleur()==Couleur.BLEU){
                                tabJLabel[x][y].setIcon(icoCibleBleu);
                            }else if(((Cible) jeu.getGrille()[x][y]).getCouleur()==Couleur.JAUNE){
                                tabJLabel[x][y].setIcon(icoCibleJaune);
                            }else if(((Cible) jeu.getGrille()[x][y]).getCouleur()==Couleur.VERT){
                                tabJLabel[x][y].setIcon(icoCibleVert);
                            }
                        } else if (jeu.getGrille()[x][y] instanceof Glace) {
                            tabJLabel[x][y].setIcon(icoGlace);
                        } else if (jeu.getGrille()[x][y] instanceof Porte){
                            if(!((Porte) jeu.getGrille()[x][y]).getOuverte()){
                                tabJLabel[x][y].setIcon(icoPorte);
                            }else tabJLabel[x][y].setIcon(icoPorteOuverte);
                        }else if (jeu.getGrille()[x][y] instanceof Bouton){
                            tabJLabel[x][y].setIcon(icoBouton);
                        } else if (jeu.getGrille()[x][y] instanceof Portal) {
                            tabJLabel[x][y].setIcon(icoPortal);
                        }else if (jeu.getGrille()[x][y] instanceof Vide) {
                            tabJLabel[x][y].setIcon(icoVide);
                        }
                    }



                }

            }
        }
    }
    private void afficherMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");
        JMenuItem newGameItem = new JMenuItem("New Game");
        JMenuItem undoItem = new JMenuItem("undo");
        JMenuItem redoItem = new JMenuItem("redo");
        JMenuItem exitItem = new JMenuItem("Exit");
        JMenuItem afficherScoreItem = new JMenuItem("Afficher score du niveau actuel");
        JMenu levelMenu = new JMenu("Select Level");

        undoItem.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                jeu.undo();
            }
        });
        redoItem.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                jeu.redo();
            }
        });
        newGameItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jeu.chargerNiveauTxt("niveau"+jeu.getNiveau()+".txt");
            }
        });
        exitItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        afficherScoreItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {jeu.afficherFichierScore();
            }
        });


        // List of available levels
        File levelsDir = new File("niveaux");
        File[] levelFiles = levelsDir.listFiles();
        if (levelFiles != null) {
            for (File levelFile : levelFiles) {
                if (levelFile.isFile()) {
                    JMenuItem levelItem = new JMenuItem(levelFile.getName());
                    levelItem.addActionListener(new ActionListener() {
                        public void actionPerformed(ActionEvent e) {
                            System.out.println(e.getActionCommand());
                            jeu.chargerNiveauTxt(e.getActionCommand());
                        }
                    });
                    levelMenu.add(levelItem);
                }
            }
        }

        gameMenu.add(newGameItem);
        gameMenu.add(levelMenu); // Add level menu to the game menu
        gameMenu.add(undoItem);
        gameMenu.add(redoItem);
        gameMenu.add(afficherScoreItem);
        gameMenu.addSeparator();// Add a separator between level menu and exit
        gameMenu.add(exitItem);

        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }

    @Override
    public void update(Observable o, Object arg) {
        mettreAJourAffichage();
        /*

        // récupérer le processus graphique pour rafraichir
        // (normalement, à l'inverse, a l'appel du modèle depuis le contrôleur, utiliser un autre processus, voir classe Executor)


        SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        mettreAJourAffichage();
                    }
                }); 
        */

    }
}
