package pl.wit.swing;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.swing.JOptionPane;

/**
 * Klasa odpowiadająca za kopiowanie plików
 * @author Michał Lewiński
 * @author Michał Różański
 * @author Michał Kamiński
 */

public class Copyprocess extends Thread  {
    /**Liczba wątków */
	private int threadCount;
    /** Folder źródłowy i folder docelowy */
	private File srcLoc, dstLoc;
    /** Maska pliku określająca, które pliki będą kopiowane */
	private String mask;
    /** Licznik skopiowanych plików */
	public int fileCount;
	
    /**
     * Konstruktor inicjalizujący proces kopiowania.
     * @param src Katalog źródłowy
     * @param dst Katalog docelowy
     * @param maska Maska filtrująca pliki do skopiowania
     * @param threadCount Liczba wątków do użycia
     */
	public Copyprocess(File src, File dst, String maska, int threadCount) {
		srcLoc = src;
		dstLoc = dst;
		mask = maska;
		this.threadCount = threadCount;
		fileCount = 0;
	}
	
    /**
     * Metoda rozpoczynajaca proces kopiowania
     */
	 public void startCopying() {
	        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
	        Pattern pattern = Pattern.compile(mask);
	        try (Stream<Path> paths = Files.walk(srcLoc.toPath())) {
	            paths
	                .filter(Files::isRegularFile)
	                .filter(path -> pattern.matcher(path.getFileName().toString()).matches())
	                .forEach(path -> executor.submit(() -> {
	                    try {
	                        Path relative = srcLoc.toPath().relativize(path);
	                        Path targetPath = dstLoc.toPath().resolve(relative);
	                        Files.createDirectories(targetPath.getParent());
	                        Files.copy(path, targetPath, StandardCopyOption.REPLACE_EXISTING);
	                        synchronized(this) {
	                        	++fileCount;
	                        }
	                        System.out.println("Skopiowano: " + path + " do " + targetPath);
	                    } catch (IOException ex) {
	                        System.err.println("Błąd kopiowania pliku: " + path + " -> " + ex.getMessage());
	                    }
	                }));
	        } catch (IOException ex) {
	            System.err.println("Błąd przeszukiwania katalogu: " + ex.getMessage());
	        }
	        executor.shutdown();
	        while(!executor.isTerminated()) {
	        }
	        JOptionPane.showMessageDialog(null,"Skopiowano "+fileCount+" plików.","Informacja", JOptionPane.PLAIN_MESSAGE);
	        
	    }
}