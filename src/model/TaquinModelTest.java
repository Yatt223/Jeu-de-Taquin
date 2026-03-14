package src.model;


/**
 * Tests unitaires du TaquinModel.
 * (Sans framework JUnit pour faciliter l'exécution directe.)
 *
 * Pour utiliser JUnit 5, remplacer chaque assert() par
 * assertEquals() / assertTrue() et annoter avec @Test.
 */
// Auteur : Yattouran, avec contributions de l'équipe pédagogique. Version 2024-06.
public class TaquinModelTest {

    private static int ok = 0;
    private static int echec = 0;

    public static void main(String[] args) {
        testPositionAdjacente();
        testPositionManhattan();
        testGrilleInitiale();
        testDeplacementValide();
        testDeplacementInvalide();
        testDeplacementMiseAJourGrille();
        testDetectionVictoire();
        testReinitialisation();
        testConstructeurGrille();
        testToString();

        System.out.println("\n=== Résultats : " + ok + " OK, " + echec + " ÉCHEC(S) ===");
        if (echec > 0) System.exit(1);
    }

    // ----------------------------------------------------------------
    // Tests Position
    // ----------------------------------------------------------------

    static void testPositionAdjacente() {
        Position p1 = new Position(1, 1);
        Position p2 = new Position(1, 2); // droite
        Position p3 = new Position(0, 1); // haut
        Position p4 = new Position(2, 2); // diagonale

        assertTrue("adjacente droite", p1.estAdjacente(p2));
        assertTrue("adjacente haut",   p1.estAdjacente(p3));
        assertFalse("diagonale non adjacente", p1.estAdjacente(p4));
        assertFalse("même case non adjacente", p1.estAdjacente(p1));
    }

    static void testPositionManhattan() {
        Position p1 = new Position(0, 0);
        Position p2 = new Position(2, 3);
        assertEqual("manhattan (0,0)→(2,3)", 5, p1.distanceManhattan(p2));
        assertEqual("manhattan identique", 0, p1.distanceManhattan(p1));
    }

    // ----------------------------------------------------------------
    // Tests TaquinModel
    // ----------------------------------------------------------------

    static void testGrilleInitiale() {
        // On crée une grille résolue manuellement pour tester
        int[][] resolue = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 0}
        };
        TaquinModel m = new TaquinModel(resolue);
        assertTrue("grille résolue détectée", m.estResolu());
        assertEqual("case vide en bas droite ligne",   2, m.getPositionVide().getLigne());
        assertEqual("case vide en bas droite colonne", 2, m.getPositionVide().getColonne());
    }

    static void testDeplacementValide() {
        // Case vide en bas à droite → on peut aller HAUT et GAUCHE
        int[][] g = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 0}
        };
        TaquinModel m = new TaquinModel(g);
        assertTrue("déplacement HAUT valide",   m.estDeplacementValide(Direction.HAUT));
        assertTrue("déplacement GAUCHE valide", m.estDeplacementValide(Direction.GAUCHE));
        assertFalse("déplacement BAS invalide",   m.estDeplacementValide(Direction.BAS));
        assertFalse("déplacement DROITE invalide", m.estDeplacementValide(Direction.DROITE));
    }

    static void testDeplacementInvalide() {
        int[][] g = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 0}
        };
        TaquinModel m = new TaquinModel(g);
        assertFalse("deplacer() retourne false si invalide",
                    m.deplacer(Direction.BAS));
        assertEqual("compteur reste 0 si invalide", 0, m.getNombreCoups());
    }

    static void testDeplacementMiseAJourGrille() {
        // Case vide en (2,2), on déplace HAUT → la case vide monte en (1,2)
        // et la tuile 6 descend en (2,2)
        int[][] g = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 0}
        };
        TaquinModel m = new TaquinModel(g);
        boolean ok = m.deplacer(Direction.HAUT);

        assertTrue("déplacement HAUT réussi", ok);
        assertEqual("tuile 6 est descendue en (2,2)", 6, m.getValeur(2, 2));
        assertEqual("case vide remontée en (1,2)",    0, m.getValeur(1, 2));
        assertEqual("position vide ligne",   1, m.getPositionVide().getLigne());
        assertEqual("position vide colonne", 2, m.getPositionVide().getColonne());
        assertEqual("compteur incrémenté",   1, m.getNombreCoups());
    }

    static void testDetectionVictoire() {
        int[][] resolue = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 0}
        };
        TaquinModel m = new TaquinModel(resolue);
        assertTrue("état résolu reconnu", m.estResolu());

        // On mélange un coup
        m.deplacer(Direction.HAUT);
        assertFalse("état non résolu après un coup", m.estResolu());
    }

    static void testReinitialisation() {
        int[][] melangee = {
            {2, 1, 3},
            {4, 5, 6},
            {7, 8, 0}
        };
        TaquinModel m = new TaquinModel(melangee);
        m.deplacer(Direction.HAUT);
        m.reinitialiser();
        assertTrue("grille résolue après reinitialiser()", m.estResolu());
        assertEqual("compteur remis à 0", 0, m.getNombreCoups());
    }

    static void testConstructeurGrille() {
        int[][] g = {
            {1, 2, 3},
            {4, 0, 6},
            {7, 5, 8}
        };
        TaquinModel m = new TaquinModel(g);
        assertEqual("taille correcte", 3, m.getTaille());
        assertEqual("valeur (1,1) = 0", 0, m.getValeur(1, 1));
        assertEqual("position vide ligne",   1, m.getPositionVide().getLigne());
        assertEqual("position vide colonne", 1, m.getPositionVide().getColonne());
    }

    static void testToString() {
        int[][] resolue = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 0}
        };
        TaquinModel m = new TaquinModel(resolue);
        String s = m.toString();
        assertTrue("toString contient '1'", s.contains("1"));
        assertTrue("toString contient '8'", s.contains("8"));
        // La case vide doit apparaître comme espace
        assertFalse("toString ne contient pas '0'", s.contains("0"));
    }

    // ----------------------------------------------------------------
    // Micro-framework d'assertions
    // ----------------------------------------------------------------

    static void assertTrue(String msg, boolean condition) {
        if (condition) { ok++; System.out.println("  ✓ " + msg); }
        else           { echec++; System.err.println("  ✗ ÉCHEC : " + msg); }
    }

    static void assertFalse(String msg, boolean condition) {
        assertTrue(msg, !condition);
    }

    static void assertEqual(String msg, int attendu, int obtenu) {
        if (attendu == obtenu) {
            ok++;
            System.out.println("  ✓ " + msg);
        } else {
            echec++;
            System.err.println("  ✗ ÉCHEC : " + msg
                + " — attendu=" + attendu + ", obtenu=" + obtenu);
        }
    }
}