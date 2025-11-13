/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modele;

/**
 * Héros du jeu
 */
public class Heros extends Entite
{
    private int num=0;

    public void setNum(int n){num=n;}
    public int getNum(){return num;}
    public Heros(Jeu _jeu, Case c, int n) {

        super(_jeu, c);
        num=n;
    }


}
