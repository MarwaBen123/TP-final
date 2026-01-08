import java.awt.Image;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Dungeon {

    private char[][] map;


    private int height;
    private int width;

    private TileManager tileManager;

    private ArrayList<Things> thingsList;


    private ArrayList<Things> renderList;


    public Dungeon(int height, int width, TileManager tileManager) {
        this.height = height;
        this.width = width;
        this.tileManager = tileManager;

        this.map = new char[height][width];
        this.thingsList = new ArrayList<>();
        this.renderList = new ArrayList<>();

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (i == 0 || j == 0 || i == height - 1 || j == width - 1) {
                    map[i][j] = 'W'; // mur
                } else {
                    map[i][j] = ' '; // vide
                }
            }
        }


        fillThingArray();

        respawnListOfThings();
    }
    public Dungeon(String fileName, TileManager tileManager) {
        this(10, 10, tileManager);

        try {
            loadMapFromFile(fileName);     // remplace la map par celle du fichier
            fillThingArray();              // liste collisions
            respawnListOfThings();         // liste affichage
        } catch (Exception e) {
            System.out.println("Erreur chargement niveau : " + e.getMessage());
        }
    }
    private void loadMapFromFile(String fileName) throws IOException {
        int h = 0;
        int w = -1;

        BufferedReader br = new BufferedReader(new FileReader(fileName));
        String line;
        while ((line = br.readLine()) != null) {
            if (w == -1) {
                w = line.length();
            } else if (line.length() != w) {
                br.close();
                throw new IOException("Fichier corrompu : lignes de tailles différentes");
            }
            h++;
        }
        br.close();

        if (h == 0 || w <= 0) {
            throw new IOException("Fichier vide");
        }

        this.height = h;
        this.width = w;
        this.map = new char[height][width];

        this.thingsList.clear();
        this.renderList.clear();

        br = new BufferedReader(new FileReader(fileName));
        int row = 0;
        while ((line = br.readLine()) != null) {
            for (int col = 0; col < width; col++) {
                map[row][col] = line.charAt(col);
            }
            row++;
        }
        br.close();
    }
    public int getHeight() { return height; }
    public int getWidth() { return width; }
    public boolean isTrapAt(int row, int col) {
        if (row < 0 || col < 0 || row >= height || col >= width) return false;
        return map[row][col] == 'P';
    }


    public void fillThingArray() {
        thingsList.clear();

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {

                int px = (int) (j * tileManager.getWidth());
                int py = (int) (i * tileManager.getHeight());


                if (map[i][j] == 'W') {
                    thingsList.add(new SolidThings(px, py,
                            (int) tileManager.getHeight(),
                            (int) tileManager.getWidth()));
                }

                else {
                    thingsList.add(new Things(px, py,
                            (int) tileManager.getHeight(),
                            (int) tileManager.getWidth()));
                }
            }
        }
    }

    public boolean isExitAt(int row, int col) {
        if (row < 0 || col < 0 || row >= height || col >= width) return false;
        return map[row][col] == 'E';
    }
    public boolean isTorchAt(int row, int col) {
        if (row < 0 || col < 0 || row >= height || col >= width) return false;
        return map[row][col] == 'T';
    }

    public void respawnListOfThings() {
        renderList.clear();
        Image trap = tileManager.getTile(3, 18);

        Image wall  = tileManager.getTile(3, 9);   // MUR
        Image floor = tileManager.getTile(7, 1);   // SOL

        Image torch1 = tileManager.getTile(10, 10);
        Image torch2 = tileManager.getTile(11, 10);
        Image[] torchFrames = new Image[]{torch1, torch2};
        Image exit = tileManager.getTile(7, 2);

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {

                int px = (int) (j * tileManager.getWidth());
                int py = (int) (i * tileManager.getHeight());

                char c = map[i][j];

                if (c == 'W') {
                    renderList.add(new SolidThings(px, py, wall));
                } else if (c == 'T') {
                    renderList.add(new Torch(px, py, torchFrames));
                } else if (c == 'P') {
                    renderList.add(new Things(px, py, trap)); // piège visible mais pas bloquant
                }
                else if (c == 'E') {
                    renderList.add(new Things(px, py, exit));
                }
                else {
                    renderList.add(new Things(px, py, floor));
                }

            }
        }
    }





    public ArrayList<Things> getRenderList() {
        return renderList;
    }

    public void displayDungeonInConsole(HitBox hero) {

        int heroRow = (int) (hero.getX() / tileManager.getHeight());
        int heroCol = (int) (hero.getY() / tileManager.getWidth());

        System.out.println("row : " + heroRow + " col : " + heroCol);

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {

                if (j == heroRow && i == heroCol)
                    System.out.print("H");
                else
                    System.out.print(map[i][j]);
            }
            System.out.println();
        }
    }

    public ArrayList<Things> getThingsList() {
        return thingsList;
    }
}