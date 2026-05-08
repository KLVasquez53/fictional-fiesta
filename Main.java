import java.util.Scanner;
import java.util.Random;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        String[] cards = {
                "El Gallo/ The Rooster", "El Diablito/The Devil", "La Dama/The Fancy Lady", "El Catrín//The Gentleman butler", "El Paraguas/The Umbrella",
                "La Sirena/the Mermaid", "La Escalera/The Ladder", "La Botella/The Bottle", "El Barril/The Barrel", "El Árbol/The Regular Tree",
                "El Melón/The Cantelope", "El Valiente/The Brave Guy", "El Gorrito/The Bonnet", "La Muerte/ The full Death", "La Pera/The Pear",
                "La Bandera/ The Flag", "El Bandolón/ The Fat Guitar", "El Violoncello/The Violin ", "La Garza/ Crane", "El Pájaro/ The Outside Bird",
                "La Mano/ The Hand", "La Bota/The Boot", "La Luna/ The Moon ", "El Cotorro/ the Inside Bird", "El Borracho/ The Drunk Man",
                "El Negrito/ The African American", "El Corazón/ The Heart", "La Sandía/The Watermelon", "El Tambor/ The Drum", "El Camarón/ The Shrimp",
                "Las Jaras/The Arrows", "El Músico/The Musican", "La Araña/ The Spider", "El Soldado/The Soldier", "La Estrella/ The Star",
                "El Cazo/ the Copper Pot", "El Mundo/ The Guy Holding the world", "El Apache/ The Indeginous Man", "El Nopal/ The Cactus", "El Alacrán/ The Scorpion",
                "La Rosa/ The Rose ", "La Calavera/ The Skull", "La Campana/ The Bell", "El Cantarito/ The Little Jug", "El Venado/ The  Deer",
                "El Sol/ The Sun", "La Corona/ The Crown", "La Chalupa/ The Lady in the Canoe", "El Pino/ The Pine Tree/Christmas Tree", "El Pescado/ The Fishie",
                "La Palma/ The Palm Tree", "La Maceta/ The Flower Pot", "El Arpa/ The Harp", "La Rana/ The Froggie"
        };


        try (Scanner input = new Scanner(System.in)) {
            Random random = new Random();

        // Track which cards have already been called
        boolean[] used = new boolean[cards.length];

        int choice = 1;
        int cardsCalled = 0;

        System.out.println("🎴 Welcome to the Lotería Caller!. Press 1 to start");
        while (choice == 1 && cardsCalled < cards.length) {

            System.out.println("\nPress 1 for a random card or 2 to stop:");
            choice = input.nextInt();

            if (choice == 1) {

                int index;

                // Pick a random unused card
                do {
                    index = random.nextInt(cards.length);
                } while (used[index]);  // repeat until unused card found

                used[index] = true;     // mark card as used
                cardsCalled++;

                System.out.println("Card: " + cards[index]);
                // Attempt to open a corresponding image file for this card (1-based index)
                try {
                    File[] candidates = new File[] {
                        new File("images/" + (index + 1) + ".png"),
                        new File("images/" + (index + 1) + ".jpg"),
                        new File("images/" + (index + 1) + ".jpeg"),
                        new File("images/" + (index + 1) + ".svg"),
                        new File("pictures/" + (index + 1) + ".png"),
                        new File("pictures/" + (index + 1) + ".jpg"),
                        new File("pictures/" + (index + 1) + ".jpeg"),
                        new File("pictures/" + (index + 1) + ".svg"),
                        new File("cards/" + (index + 1) + ".png"),
                        new File("cards/" + (index + 1) + ".jpg"),
                        new File((index + 1) + ".png"),
                        new File((index + 1) + ".jpg"),
                        new File((index + 1) + ".jpeg"),
                        new File((index + 1) + ".svg")
                    };
                    File img = null;
                    for (File f : candidates) {
                        if (f.exists()) { img = f; break; }
                    }
                    if (img != null) {
                        if (Desktop.isDesktopSupported()) {
                            Desktop.getDesktop().open(img);
                        } else {
                            System.out.println("Image found at: " + img.getAbsolutePath());
                        }
                    } else {
                        System.out.println("No image found for card " + (index + 1));
                    }
                } catch (IOException e) {
                    System.out.println("Unable to open image: " + e.getMessage());
                }

            } else if (choice == 2) {
                System.out.println("Game is over.");
            } else {
                System.out.println("Invalid choice. Try again.");
                choice = 1; // keep looping
            }
        }

        // If all cards were used
        if (cardsCalled == cards.length) {
            System.out.println("\n All cards have been called!");
        }


    }
}

}
