import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {
    private static final int PORT = 8000;
    private static final String[] CARDS = {
            "El Gallo / The Rooster", "El Diablito / The Devil", "La Dama / The Fancy Lady", "El Catrin / The Gentleman", "El Paraguas / The Umbrella",
            "La Sirena / The Mermaid", "La Escalera / The Ladder", "La Botella / The Bottle", "El Barril / The Barrel", "El Arbol / The Tree",
            "El Melon / The Melon", "El Valiente / The Brave Man", "El Gorrito / The Cap", "La Muerte / Death", "La Pera / The Pear",
            "La Bandera / The Flag", "El Bandolon / The Guitar", "El Violoncello / The Cello", "La Garza / The Heron", "El Pajaro / The Bird",
            "La Mano / The Hand", "La Bota / The Boot", "La Luna / The Moon", "El Cotorro / The Parrot", "El Borracho / The Drunk",
            "El Negrito / The Little Black Figure", "El Corazon / The Heart", "La Sandia / The Watermelon", "El Tambor / The Drum", "El Camaron / The Shrimp",
            "Las Jaras / The Arrows", "El Musico / The Musician", "La Arana / The Spider", "El Soldado / The Soldier", "La Estrella / The Star",
            "El Cazo / The Pot", "El Mundo / The World", "El Apache / The Apache", "El Nopal / The Cactus", "El Alacrán / The Scorpion",
            "La Rosa / The Rose", "La Calavera / The Skull", "La Campana / The Bell", "El Cantarito / The Little Jug", "El Venado / The Deer",
            "El Sol / The Sun", "La Corona / The Crown", "La Chalupa / The Canoe", "El Pino / The Pine Tree", "El Pescado / The Fish",
            "La Palma / The Palm Tree", "La Maceta / The Flower Pot", "El Arpa / The Harp", "La Rana / The Frog"
    };

    public static void main(String[] args) throws IOException {
        LoteriaGame game = new LoteriaGame(CARDS);

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", exchange -> handleRoot(exchange));
        server.createContext("/pictures/", exchange -> handlePicture(exchange));
        server.createContext("/api/state", exchange -> handleState(exchange, game));
        server.createContext("/api/next", exchange -> handleNext(exchange, game));
        server.createContext("/api/reset", exchange -> handleReset(exchange, game));
        server.setExecutor(null);
        server.start();

        System.out.println("Loteria Caller running at http://localhost:" + PORT);
        System.out.println("Open the page in your browser and use the Call Card button.");
    }

    private static void handleRoot(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain; charset=utf-8");
            return;
        }

        sendResponse(exchange, 200, buildHtml(), "text/html; charset=utf-8");
    }

    private static void handlePicture(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain; charset=utf-8");
            return;
        }

        String requestPath = exchange.getRequestURI().getPath();
        String fileName = requestPath.substring("/pictures/".length());
        Path imagePath = Paths.get("pictures", "pictures", fileName).normalize();
        Path basePath = Paths.get("pictures", "pictures").toAbsolutePath().normalize();

        if (!imagePath.toAbsolutePath().normalize().startsWith(basePath) || !Files.exists(imagePath)) {
            sendResponse(exchange, 404, "Not Found", "text/plain; charset=utf-8");
            return;
        }

        byte[] imageBytes = Files.readAllBytes(imagePath);
        String contentType = fileName.toLowerCase().endsWith(".png") ? "image/png" : "application/octet-stream";
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "public, max-age=86400");
        exchange.sendResponseHeaders(200, imageBytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(imageBytes);
        }
    }

    private static void handleState(HttpExchange exchange, LoteriaGame game) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain; charset=utf-8");
            return;
        }

        sendResponse(exchange, 200, game.toJson(), "application/json; charset=utf-8");
    }

    private static void handleNext(HttpExchange exchange, LoteriaGame game) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain; charset=utf-8");
            return;
        }

        sendResponse(exchange, 200, game.nextCardJson(), "application/json; charset=utf-8");
    }

    private static void handleReset(HttpExchange exchange, LoteriaGame game) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain; charset=utf-8");
            return;
        }

        game.reset();
        sendResponse(exchange, 200, game.toJson(), "application/json; charset=utf-8");
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static String buildHtml() {
        return "<!DOCTYPE html>"
                + "<html lang='en'>"
                + "<head>"
                + "<meta charset='UTF-8'>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
                + "<title>Loteria Caller</title>"
                + "<style>"
                + ":root{--bg:#f4efe2;--panel:#fffaf0;--panel-2:#f7e8c7;--text:#1f1c18;--muted:#6d6256;--accent:#b23a2f;--accent-2:#1f6f78;--shadow:0 20px 60px rgba(0,0,0,.12);}"
                + "*{box-sizing:border-box;}"
                + "html{height:100%;overflow:hidden;}"
                + "body{margin:0;font-family:system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial,sans-serif;background:radial-gradient(circle at top,#fff7ea 0,#f4efe2 45%,#eadfc5 100%);color:var(--text);height:100%;overflow:hidden;}"
                + ".wrap{max-width:1200px;height:100vh;margin:0 auto;padding:6px 8px 8px;display:grid;grid-template-rows:clamp(116px,24vh,152px) minmax(0,1fr);gap:6px;}"
                + ".hero{display:grid;gap:8px;grid-template-columns:1.35fr .65fr;align-items:stretch;min-height:0;}"
                + ".titleCard,.sideCard,.historyCard{background:rgba(255,250,240,.9);backdrop-filter:blur(10px);border:1px solid rgba(97,71,34,.14);box-shadow:var(--shadow);border-radius:28px;}"
                + ".titleCard{padding:10px 12px;position:relative;overflow:hidden;min-height:0;}"
                + ".titleCard:before,.titleCard:after{content:'';position:absolute;border-radius:999px;opacity:.25;pointer-events:none;}"
                + ".titleCard:before{width:96px;height:96px;background:#f0c36a;top:-36px;right:-14px;}"
                + ".titleCard:after{width:72px;height:72px;background:#c96f5d;bottom:-30px;left:-12px;}"
                + ".eyebrow{display:inline-flex;gap:8px;align-items:center;background:rgba(178,58,47,.12);color:var(--accent);padding:5px 10px;border-radius:999px;font-weight:700;letter-spacing:.02em;font-size:.72rem;}"
                + ".title{font-size:clamp(1.15rem,2.1vw,1.9rem);line-height:1;margin:6px 0 4px;max-width:100%;}"
                + ".subtitle{display:none;}"
                + ".controls{display:flex;flex-wrap:wrap;gap:5px;margin-top:6px;}"
                + "button{border:none;border-radius:10px;padding:6px 9px;font-size:.7rem;font-weight:700;cursor:pointer;transition:transform .15s ease,box-shadow .15s ease,opacity .15s ease;}"
                + "button:hover{transform:translateY(-2px);}"
                + ".primary{background:linear-gradient(135deg,var(--accent),#8f2d26);color:#fff;box-shadow:0 10px 24px rgba(178,58,47,.3);}"
                + ".secondary{background:linear-gradient(135deg,#1f6f78,#174e55);color:#fff;box-shadow:0 10px 24px rgba(31,111,120,.26);}"
                + ".ghost{background:#fff4e2;color:#5e4731;border:1px solid rgba(94,71,49,.15);}"
                + ".sideCard{padding:8px;display:grid;gap:6px;min-height:0;}"
                + ".metricGrid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:5px;}"
                + ".metric{background:linear-gradient(180deg,#fff, #f7edda);border:1px solid rgba(97,71,34,.1);border-radius:10px;padding:7px;}"
                + ".metric span{display:block;color:var(--muted);font-size:.6rem;margin-bottom:1px;}"
                + ".metric strong{font-size:.95rem;}"
                + ".cardStage{display:grid;grid-template-columns:minmax(0,1.35fr) minmax(240px,.65fr);gap:8px;align-items:start;min-height:0;overflow:hidden;}"
                + ".currentCard,.historyCard{background:rgba(255,250,240,.92);border:1px solid rgba(97,71,34,.12);box-shadow:var(--shadow);border-radius:28px;}"
                + ".currentCard{padding:4px;display:flex;flex-direction:column;justify-content:center;align-items:center;min-height:0;}"
                + ".cardLabel{font-size:.58rem;text-transform:uppercase;letter-spacing:.14em;color:var(--muted);font-weight:800;}"
                + ".cardFace{display:grid;place-items:center;flex:1;padding:3px;border-radius:11px;background:linear-gradient(135deg,#1f1c18,#3a2d23 55%,#6e4d38);color:#fff;position:relative;overflow:hidden;text-align:center;min-height:0;}"
                + ".cardFace:before{content:'';position:absolute;inset:4px;border:1px solid rgba(255,255,255,.18);border-radius:8px;}"
                + ".cardArt{display:grid;gap:6px;place-items:center;position:relative;z-index:1;width:100%;max-width:100%;}"
                + ".cardImage{width:100%;max-width:800px;height:auto;max-height:calc(100vh - 300px);aspect-ratio:3/4;object-fit:contain;border-radius:8px;box-shadow:0 14px 40px rgba(0,0,0,.26);background:#efe3c7;}"
                + ".cardName{font-size:clamp(.62rem,.9vw,.8rem);line-height:1.02;font-weight:900;max-width:12ch;margin:0 auto;position:relative;z-index:1;}"
                + ".cardCount{margin-top:0;color:rgba(255,255,255,.78);font-size:.5rem;position:relative;z-index:1;}"
                + ".progress{height:6px;border-radius:999px;background:#f0e3ca;overflow:hidden;margin-top:4px;border:1px solid rgba(97,71,34,.12);}"
                + ".progress div{height:100%;width:0;background:linear-gradient(90deg,var(--accent-2),#7dc0a5);transition:width .25s ease;}"
                + ".historyCard{padding:8px;display:flex;flex-direction:column;min-height:0;overflow:hidden;width:100%;}"
                + ".historyList{list-style:none;padding:0;margin:0;display:grid;grid-template-columns:repeat(auto-fill,minmax(120px,1fr));gap:4px;overflow:hidden;max-height:140px;}"
                + ".historyList li{padding:4px;border-radius:9px;background:#fff;border:1px solid rgba(97,71,34,.09);display:flex;align-items:center;gap:4px;min-width:0;}"
                + ".historyThumb{width:24px;height:32px;object-fit:cover;border-radius:5px;background:#f0e3ca;border:1px solid rgba(97,71,34,.12);flex:0 0 auto;}"
                + ".historyContent{display:flex;align-items:center;gap:4px;min-width:0;width:100%;}"
                + ".historyText{display:grid;gap:0;min-width:0;}"
                + ".historyIndex{color:var(--muted);font-weight:800;font-size:.58rem;letter-spacing:.08em;}"
                + ".historyName{font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}"
                + ".allHistoryCard{background:rgba(255,250,240,.92);border:1px solid rgba(97,71,34,.12);box-shadow:var(--shadow);border-radius:28px;padding:8px;display:flex;flex-direction:column;width:100%;}"
                + ".allHistoryList{list-style:none;padding:0;margin:0;display:flex;flex-wrap:wrap;gap:6px;overflow-y:auto;max-height:200px;}"
                + ".allHistoryItem{background:#fff;border:1px solid rgba(97,71,34,.09);border-radius:10px;padding:8px 10px;font-size:.75rem;font-weight:700;white-space:nowrap;display:flex;align-items:center;gap:6px;}"
                + ".allHistoryNumber{color:var(--muted);font-size:.65rem;font-weight:800;}"
                + ".status{color:var(--muted);font-size:.68rem;margin-top:0;line-height:1.15;}"
                + "@media (max-width: 920px){body{overflow:auto;height:auto;}.wrap{height:auto;min-height:100vh;grid-template-rows:auto auto;}.hero,.cardStage{grid-template-columns:1fr;}.cardStage,.hero{overflow:visible;}.historyList{grid-template-columns:1fr;}.currentCard,.historyCard{min-height:auto;}}"
                + "@media (max-width: 640px){.wrap{padding:12px;gap:10px;}.titleCard,.sideCard,.currentCard,.historyCard{border-radius:20px;}.metricGrid{grid-template-columns:1fr;}.controls button{width:100%;}}"
                + "</style>"
                + "</head>"
                + "<body>"
                + "<main class='wrap'>"
                + "<section class='hero'>"
                + "<div class='titleCard'>"
                + "<div class='eyebrow'>Live Loteria Caller</div>"
                + "<h1 class='title'>Call the next card with one tap.</h1>"
                + "<p class='subtitle'>A bright, simple caller built from your Java code. Keep the game moving, track what has been called, and reset instantly when the round ends.</p>"
                + "<div class='controls'>"
                + "<button class='primary' id='nextBtn'>Call Next Card</button>"
                + "<button class='secondary' id='resetBtn'>Start New Round</button>"
                + "<button class='ghost' id='copyBtn'>Copy Current Card</button>"
                + "</div>"
                + "</div>"
                + "<aside class='sideCard'>"
                + "<div class='metricGrid'>"
                + "<div class='metric'><span>Called</span><strong id='calledCount'>0</strong></div>"
                + "<div class='metric'><span>Remaining</span><strong id='remainingCount'>54</strong></div>"
                + "</div>"
                + "<p class='status' id='statusText'>Press Call Next Card to begin the round.</p>"
                + "</aside>"
                + "</section>"
                + "<section class='cardStage'>"
                + "<article class='currentCard'>"
                + "<div class='cardLabel'>Current Card</div>"
                + "<div class='cardFace'><div class='cardArt'><img id='currentImage' class='cardImage' alt='Current loteria card' src='/pictures/54.png'><div><h2 class='cardName' id='currentCard'>No card yet</h2><div class='cardCount' id='currentMeta'>Tap the button to draw the first card</div></div></div></div>"
                + "</article>"
                + "<article class='historyCard'>"
                + "<div class='cardLabel'>Previous Cards Called</div>"
                + "<ul class='historyList' id='historyList'></ul>"
                + "</article>"
                + "</section>"
                + "<section class='allHistoryCard'>"
                + "<div class='cardLabel'>All Called Cards</div>"
                + "<ul class='allHistoryList' id='allHistoryList'></ul>"
                + "</section>"
                + "</main>"
                + "<script>"
                + "const currentCard = document.getElementById('currentCard');"
                + "const currentMeta = document.getElementById('currentMeta');"
                + "const calledCount = document.getElementById('calledCount');"
                + "const remainingCount = document.getElementById('remainingCount');"
                + "const statusText = document.getElementById('statusText');"
                + "const historyList = document.getElementById('historyList');"
                + "const allHistoryList = document.getElementById('allHistoryList');"
                + "const currentImage = document.getElementById('currentImage');"
                + "const nextBtn = document.getElementById('nextBtn');"
                + "const resetBtn = document.getElementById('resetBtn');"
                + "const copyBtn = document.getElementById('copyBtn');"
                + "let lastCard = '';"
                + "async function fetchState(){const response=await fetch('/api/state');return await response.json();}"
                + "function imageFor(index){return '/pictures/' + (index + 1) + '.png';}"
                + "function render(state){"
                + "currentCard.textContent = state.currentCard || 'No card yet';"
                + "currentMeta.textContent = state.currentCard ? ('Card ' + state.called + ' of ' + state.total) : 'Tap the button to draw the first card';"
                + "currentImage.src = state.currentCardIndex >= 0 ? imageFor(state.currentCardIndex) : '/pictures/54.png';"
                + "currentImage.alt = state.currentCard || 'Current loteria card';"
                + "calledCount.textContent = state.called;"
                + "remainingCount.textContent = state.remaining;"
                + "statusText.textContent = state.message;"
                + "const recentHistory = state.history.slice(-6);"
                + "historyList.innerHTML = recentHistory.map(function(entry, index){var historyNumber = state.history.length - recentHistory.length + index + 1;return '<li><div class=\\'historyContent\\'><img class=\\'historyThumb\\' src=\\'' + imageFor(entry.index) + '\\' alt=\\'' + entry.card + '\\'><div class=\\'historyText\\'><span class=\\'historyIndex\\'>#' + historyNumber + '</span><span class=\\'historyName\\'>' + entry.card + '</span></div></div></li>';}).join('');"
                + "allHistoryList.innerHTML = state.history.map(function(entry, index){return '<li class=\\'allHistoryItem\\'><span class=\\'allHistoryNumber\\'>#' + (index + 1) + '</span><span>' + entry.card + '</span></li>';}).join('');"
                + "nextBtn.disabled = state.finished;"
                + "lastCard = state.currentCard || lastCard;"
                + "}"
                + "async function callNext(){const response=await fetch('/api/next',{method:'POST'});render(await response.json());}"
                + "async function resetRound(){const response=await fetch('/api/reset',{method:'POST'});render(await response.json());}"
                + "async function copyCurrent(){if(!lastCard){return;}try{await navigator.clipboard.writeText(lastCard);statusText.textContent='Copied current card to clipboard.';}catch(error){statusText.textContent='Clipboard access was blocked by the browser.';}}"
                + "nextBtn.addEventListener('click', callNext);"
                + "resetBtn.addEventListener('click', resetRound);"
                + "copyBtn.addEventListener('click', copyCurrent);"
                + "fetchState().then(render).catch(function(){statusText.textContent='Could not load the caller state.';});"
                + "</script>"
                + "</body></html>";
    }

    private static class LoteriaGame {
        private final List<String> masterDeck;
        private final List<String> deck;
        private final List<String> history;
        private final List<Integer> historyIndices;
        private String currentCard;
        private int currentCardIndex;
        private boolean started;
        private boolean finished;

        private LoteriaGame(String[] cards) {
            masterDeck = new ArrayList<String>(cards.length);
            Collections.addAll(masterDeck, cards);
            deck = new ArrayList<String>(masterDeck);
            history = new ArrayList<String>();
            historyIndices = new ArrayList<Integer>();
            currentCardIndex = -1;
            shuffleDeck();
        }

        private synchronized void reset() {
            deck.clear();
            deck.addAll(masterDeck);
            history.clear();
            historyIndices.clear();
            currentCard = null;
            currentCardIndex = -1;
            started = false;
            finished = false;
            shuffleDeck();
        }

        private synchronized String nextCardJson() {
            if (finished) {
                return toJson();
            }

            started = true;
            if (deck.isEmpty()) {
                finished = true;
                return toJson();
            }

            currentCardIndex = findCardIndex(deck.remove(0));
            currentCard = masterDeck.get(currentCardIndex);
            history.add(currentCard);
            historyIndices.add(Integer.valueOf(currentCardIndex));
            if (deck.isEmpty()) {
                finished = true;
            }

            return toJson();
        }

        private synchronized String toJson() {
            int called = history.size();
            int total = masterDeck.size();
            int remaining = total - called;
            int progress = total == 0 ? 0 : (int) Math.round((called * 100.0) / total);
            String message;
            if (finished) {
                message = "All cards have been called. Start a new round to play again.";
            } else if (started) {
                message = currentCard == null ? "Round is ready." : "Now calling: " + currentCard;
            } else {
                message = "Press Call Next Card to begin the round.";
            }

            StringBuilder json = new StringBuilder();
            json.append('{');
            json.append("\"started\":").append(started).append(',');
            json.append("\"finished\":").append(finished).append(',');
            json.append("\"called\":").append(called).append(',');
            json.append("\"remaining\":").append(remaining).append(',');
            json.append("\"total\":").append(total).append(',');
            json.append("\"progress\":").append(progress).append(',');
            json.append("\"currentCardIndex\":").append(currentCardIndex).append(',');
            json.append("\"currentCard\":").append(toJsonString(currentCard)).append(',');
            json.append("\"message\":").append(toJsonString(message)).append(',');
            json.append("\"history\":").append(toJsonHistoryArray());
            json.append('}');
            return json.toString();
        }

        private int findCardIndex(String card) {
            for (int index = 0; index < masterDeck.size(); index++) {
                if (masterDeck.get(index).equals(card)) {
                    return index;
                }
            }

            return -1;
        }

        private void shuffleDeck() {
            Collections.shuffle(deck);
        }

        private String toJsonHistoryArray() {
            StringBuilder json = new StringBuilder();
            json.append('[');
            for (int index = 0; index < history.size(); index++) {
                if (index > 0) {
                    json.append(',');
                }
                json.append('{');
                json.append("\"index\":").append(historyIndices.get(index).intValue()).append(',');
                json.append("\"card\":").append(toJsonString(history.get(index)));
                json.append('}');
            }
            json.append(']');
            return json.toString();
        }

        private String toJsonString(String value) {
            if (value == null) {
                return "null";
            }

            StringBuilder escaped = new StringBuilder();
            escaped.append('"');
            for (int index = 0; index < value.length(); index++) {
                char character = value.charAt(index);
                switch (character) {
                    case '"':
                        escaped.append("\\\"");
                        break;
                    case '\\':
                        escaped.append("\\\\");
                        break;
                    case '\b':
                        escaped.append("\\b");
                        break;
                    case '\f':
                        escaped.append("\\f");
                        break;
                    case '\n':
                        escaped.append("\\n");
                        break;
                    case '\r':
                        escaped.append("\\r");
                        break;
                    case '\t':
                        escaped.append("\\t");
                        break;
                    default:
                        if (character < 0x20) {
                            escaped.append(String.format("\\u%04x", (int) character));
                        } else {
                            escaped.append(character);
                        }
                }
            }
            escaped.append('"');
            return escaped.toString();
        }
    }
}