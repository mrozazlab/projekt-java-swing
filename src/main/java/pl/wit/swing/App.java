package pl.wit.swing;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

/**
 * Główna klasa plikacji SWING do wielowątkowego kopiowania katalogów
 * @author Michał Lewiński
 * @author Michał Różański
 * @author Michał Kamiński
 */

public class App extends JFrame implements ActionListener{
	
	/** Pole służące do wyboru folderu źródłowego*/
	private JFileChooser srcChooser;
	/** Pole służące do wyboru folderu docelowego*/
	private JFileChooser dstChooser;
	/** Przycisk służący do uruchomienia kopiowania*/
	private JButton button;
	/** Pola tekstowe na maskę plików oraz liczbę wątków*/
	private JTextField maska, watki;
	/** Zmienna przechowująca liczbę wątków */
	int threadcount;
	
	/** Metoda main uruchamiająca aplikację */
	public static void main(String[] args) {
	new App();	
}

	/** Konstruktor app tworzący interfejs graficzny */
	public App() {
        setTitle("Aplikacja SWING do wielowątkowego kopiowania katalogu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

    	/** Panel przechowujący pola służące do wyboru katalogu źródłowego i docelowego  */
        JPanel fileChooserPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        srcChooser = new JFileChooser();
        srcChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        dstChooser = new JFileChooser();
        dstChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooserPanel.add(srcChooser);
        fileChooserPanel.add(dstChooser);              

    	/** Panel opcji przechowujący pola służące do ustawienia maski oraz ilości wątków */
        JPanel optionsPanel = new JPanel(new FlowLayout());
        JLabel maskLabel = new JLabel("Maska:");
        optionsPanel.add(maskLabel);
        maska = new JTextField("*.*", 8);
        optionsPanel.add(maska);
        maska.setHorizontalAlignment(JTextField.CENTER);
        
        JLabel threadsLabel = new JLabel("Wątki:");
        optionsPanel.add(threadsLabel);
        watki = new JTextField("8",8);
        optionsPanel.add(watki);
        watki.setHorizontalAlignment(JTextField.CENTER);

    	/** Panel startu przechowujący przycisk startu */
        JPanel startPanel = new JPanel();
        button = new JButton("Start");
        startPanel.add(button);
		button.addActionListener(this);

    	/** Panel dolny przechowujący panel opcji i startu */
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(optionsPanel, BorderLayout.NORTH);
        bottomPanel.add(startPanel, BorderLayout.SOUTH);

        add(fileChooserPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
	
	/** Obsługa przycisku start
	 * Waliduje dane oraz uruchamia proces kopiowania 
	 * @param e zdarzenie akcji*/
	@Override
	public void actionPerformed(ActionEvent e) {
 		Object source = e.getSource(); 

 		if(source == button)
 		{		
 			String mask = maska.getText();
 			if(verifyMask(mask) && srcChooser.getSelectedFile() != null && dstChooser.getSelectedFile() != null && watki.getText().matches("[0-9]+")) {
 				String usableMask = convertToUsableMask(mask);
 				threadcount = Integer.parseInt(watki.getText());
 				JOptionPane.showMessageDialog(null,"Dane poprawne. Uruchomiono program.","Informacja", JOptionPane.PLAIN_MESSAGE);
 				//ExecutorService es = Executors.newFixedThreadPool(n);
 				Copyprocess cp = new Copyprocess(srcChooser.getSelectedFile(), dstChooser.getSelectedFile(), usableMask, threadcount);
 				cp.startCopying();
 			}
 			else if(srcChooser.getSelectedFile() == null || dstChooser.getSelectedFile() == null){
 				JOptionPane.showMessageDialog(null,"Brak folderu zródłowego lub docelowego.","Błąd",JOptionPane.ERROR_MESSAGE);
 			}else if(!verifyMask(mask))
 				JOptionPane.showMessageDialog(null,"Błędna maska, podaj prawidłową maskę.","Błąd",JOptionPane.ERROR_MESSAGE);
 			} else {
 				JOptionPane.showMessageDialog(null,"Błędna liczba wątków, podaj prawidłową liczbę wątków.","Błąd",JOptionPane.ERROR_MESSAGE);
 			}
 		}
	
	/**
	 * Metoda weryfikująca poprawność maski plików.
	 * @param mask	string zawierający maskę do weryfikacji
	 * @return true jeśli maska jest poprawna, false w przeciwnym wypadku
	 */
	public Boolean verifyMask(String mask) {
		if(mask.matches("[A-Za-z0-9_@#---^]+"+"\\."+"[a-z]+|\\*\\.\\*|\\*\\.[a-z]+|[A-Za-z0-9*_]+\\.\\*")) {
			return true;
		}else
			return false;
	}
	
    /**
     * Metoda konwertująca maskę plików .
     * @param maskOld Maska która podał użytkownik
     * @return Maska przekształcona do formy umożliwiającej dopasowanie nazw plików 
     */
	public String convertToUsableMask(String maskOld) {
		boolean flagDot = false;
	    StringBuilder usableMask = new StringBuilder();
	    for (char c : maskOld.toCharArray()) {
	        if (c=='*' && !flagDot) {
	            usableMask.append("[A-Za-z0-9_@#-^]+");
	        }else if(c=='*' && flagDot) {
	        	 usableMask.append("[a-z]*");
	        }
	        else if(c=='.') {
	        	usableMask.append('.');
	        	flagDot = true;
	        }
	        else usableMask.append(c);
	    }
	    return usableMask.toString();
	}
}
