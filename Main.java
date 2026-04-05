import java.util.*;

// =======================
// ====== FACADE =========
// =======================

// Подсистемы

class TV {
    public void on() {
        System.out.println("TV включен");
    }

    public void off() {
        System.out.println("TV выключен");
    }

    public void setChannel(String channel) {
        System.out.println("TV переключен на канал: " + channel);
    }

    public void setInput(String input) {
        System.out.println("TV источник: " + input);
    }
}

class AudioSystem {
    private int volume = 10;

    public void on() {
        System.out.println("Аудиосистема включена");
    }

    public void off() {
        System.out.println("Аудиосистема выключена");
    }

    public void setVolume(int volume) {
        this.volume = volume;
        System.out.println("Громкость установлена: " + volume);
    }
}

class DVDPlayer {
    public void play() {
        System.out.println("DVD воспроизведение");
    }

    public void pause() {
        System.out.println("DVD пауза");
    }

    public void stop() {
        System.out.println("DVD остановлен");
    }
}

class GameConsole {
    public void on() {
        System.out.println("Консоль включена");
    }

    public void startGame() {
        System.out.println("Игра запущена");
    }

    public void off() {
        System.out.println("Консоль выключена");
    }
}

// Фасад

class HomeTheaterFacade {
    private TV tv;
    private AudioSystem audio;
    private DVDPlayer dvd;
    private GameConsole console;

    public HomeTheaterFacade(TV tv, AudioSystem audio, DVDPlayer dvd, GameConsole console) {
        this.tv = tv;
        this.audio = audio;
        this.dvd = dvd;
        this.console = console;
    }

    public void watchMovie() {
        System.out.println("\n=== Режим: просмотр фильма ===");
        tv.on();
        tv.setInput("DVD");
        audio.on();
        audio.setVolume(15);
        dvd.play();
    }

    public void listenMusic() {
        System.out.println("\n=== Режим: музыка ===");
        tv.on();
        tv.setInput("AUDIO");
        audio.on();
        audio.setVolume(20);
    }

    public void playGame() {
        System.out.println("\n=== Режим: игра ===");
        tv.on();
        tv.setInput("HDMI");
        audio.on();
        console.on();
        console.startGame();
    }

    public void setVolume(int volume) {
        audio.setVolume(volume);
    }

    public void shutdown() {
        System.out.println("\n=== Выключение системы ===");
        dvd.stop();
        console.off();
        audio.off();
        tv.off();
    }
}

// =======================
// ===== COMPOSITE =======
// =======================

// Компонент

abstract class FileSystemComponent {
    protected String name;

    public FileSystemComponent(String name) {
        this.name = name;
    }

    public abstract void display(String indent);

    public abstract int getSize();
}

// Файл

class File extends FileSystemComponent {
    private int size;

    public File(String name, int size) {
        super(name);
        this.size = size;
    }

    @Override
    public void display(String indent) {
        System.out.println(indent + "Файл: " + name + " (" + size + " KB)");
    }

    @Override
    public int getSize() {
        return size;
    }
}

// Папка

class Directory extends FileSystemComponent {
    private List<FileSystemComponent> components = new ArrayList<>();

    public Directory(String name) {
        super(name);
    }

    public void add(FileSystemComponent component) {
        if (components.contains(component)) {
            System.out.println("Уже существует: " + component.name);
            return;
        }
        components.add(component);
    }

    public void remove(FileSystemComponent component) {
        if (!components.contains(component)) {
            System.out.println("Не найдено: " + component.name);
            return;
        }
        components.remove(component);
    }

    @Override
    public void display(String indent) {
        System.out.println(indent + "Папка: " + name);
        for (FileSystemComponent component : components) {
            component.display(indent + "  ");
        }
    }

    @Override
    public int getSize() {
        int total = 0;
        for (FileSystemComponent component : components) {
            total += component.getSize();
        }
        return total;
    }
}

// =======================
// ===== CLIENT CODE =====
// =======================

public class Main {
    public static void main(String[] args) {

        // ===== FACADE =====
        TV tv = new TV();
        AudioSystem audio = new AudioSystem();
        DVDPlayer dvd = new DVDPlayer();
        GameConsole console = new GameConsole();

        HomeTheaterFacade home = new HomeTheaterFacade(tv, audio, dvd, console);

        home.watchMovie();
        home.setVolume(12);
        home.playGame();
        home.listenMusic();
        home.shutdown();

        // ===== COMPOSITE =====
        System.out.println("\n==============================");
        System.out.println("ФАЙЛОВАЯ СИСТЕМА");
        System.out.println("==============================");

        Directory root = new Directory("Root");

        File file1 = new File("file1.txt", 10);
        File file2 = new File("file2.txt", 20);

        Directory folder1 = new Directory("Folder1");
        Directory folder2 = new Directory("Folder2");

        File file3 = new File("file3.txt", 30);

        folder1.add(file1);
        folder1.add(file2);

        folder2.add(file3);

        root.add(folder1);
        root.add(folder2);

        // Проверки
        root.add(folder1); // уже существует
        root.remove(new File("fake.txt", 5)); // не найден

        root.display("");

        System.out.println("\nОбщий размер: " + root.getSize() + " KB");
    }
}
