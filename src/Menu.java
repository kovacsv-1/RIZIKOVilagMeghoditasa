import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowEvent;
import java.io.File;
import javax.swing.*;


/**
 * Represents the main menu of the application. This class creates a graphical user interface
 * that allows the user to start a game, load a saved game, adjust the number of players, 
 * or exit the application.
 */
public class Menu {

	private static JButton[] jb; //array to store all JButtons in the menu, useful for testing
	private static JLabel[] jl; //array to store all JLabels in the menu, useful for testing

	/**
     * Default constructor for the Menu class.
     */
	public Menu() {
	}

	/**
     * The main method initializes and displays the menu.
     *
     * @param args command-line arguments (not used)
     */
	public static void main(String[] args) {
		menu(null);
	}
	
	/**
     * Creates and displays the main menu. Includes options to start a new game, 
     * load last saved game, adjust the number of players, or exit the application.
     *
     * @param winner the name of the previous winner to display on the menu
     */
	public static void menu(String winner) {
		JFrame f = new JFrame(); 
		f.setSize(1920, 1080);
		f.setResizable(false);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		f.setUndecorated(true);
        f.setLayout(null);
		f.setVisible(true);
		JLabel prevWinner = new JLabel(winner);
		prevWinner.setBounds(840, 300, 200, 80);
		prevWinner.setHorizontalAlignment(JLabel.CENTER);
		f.add(prevWinner);
		JButton play = new JButton("JÁTÉK KEZDÉSE");
		play.setBounds(840, 400, 200, 80);
		f.add(play);
		JButton load = new JButton("JÁTÉK FOLYTATÁSA");
		load.setBounds(840, 500, 200, 80);
		f.add(load);
		JLabel playerCount = new JLabel("JÁTÉKOSOK SZÁMA: 3");
		playerCount.setBounds(840, 600, 200, 80);
		playerCount.setHorizontalAlignment(JLabel.CENTER);
		f.add(playerCount);
		JButton minusPlayer = new JButton("-");
		minusPlayer.setBounds(790, 600, 50, 80);
		f.add(minusPlayer);
		JButton plusPlayer = new JButton("+");
		plusPlayer.setBounds(1040, 600, 50, 80);
		f.add(plusPlayer);
		JButton exit = new JButton("KILÉPÉS");
		exit.setBounds(840, 800, 200, 80);
		f.add(exit);
		f.repaint();
		jb = new JButton[] {play, load, minusPlayer, plusPlayer, exit};
		jl = new JLabel[] {playerCount, prevWinner};
		
		for (int i = 0; i < jb.length; ++i) {
			MouseListener[] ml = jb[i].getMouseListeners();
			for (MouseListener m : ml) {
				jb[i].removeMouseListener(m);
			}
		}
		play.addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent  e) {
		    	if (SwingUtilities.isLeftMouseButton(e)) {
		    		f.remove(plusPlayer);f.remove(minusPlayer);
		    		f.remove(playerCount);f.remove(play);f.remove(load);f.remove(prevWinner);
		    		GameLoop.Loop(f, Character.getNumericValue(playerCount.getText().charAt(playerCount.getText().length() - 1)));
			    }
		    }
		});
		plusPlayer.addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent  e) {
		    	int curr = Character.getNumericValue(playerCount.getText().charAt(playerCount.getText().length() - 1));
		    	if (SwingUtilities.isLeftMouseButton(e)) {
			    	if (curr < 6) {
			    		curr += 1;
			    		playerCount.setText("JÁTÉKOSOK SZÁMA: " + curr);
			    	}
			    	else {
			    		playerCount.setText("JÁTÉKOSOK SZÁMA: 3");
			    	}
			    }
		    }
		});
		minusPlayer.addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent  e) {
		    	int curr = Character.getNumericValue(playerCount.getText().charAt(playerCount.getText().length() - 1));
		    	if (SwingUtilities.isLeftMouseButton(e)) {
			    	if (curr > 3) {
			    		curr -= 1;
			    		playerCount.setText("JÁTÉKOSOK SZÁMA: " + curr);
			    	}
			    	else {
			    		playerCount.setText("JÁTÉKOSOK SZÁMA: 6");
			    	}
			    }
		    }
		});
		exit.addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent  e) {
		    	if (SwingUtilities.isLeftMouseButton(e)) {
		    		f.dispatchEvent(new WindowEvent(f, WindowEvent.WINDOW_CLOSING));
			    }
		    }
		});
		
		if (new File("saveData.xml").exists()) {
			load.addMouseListener(new MouseAdapter() {
			    @Override
			    public void mousePressed(MouseEvent  e) {
			    	if (SwingUtilities.isLeftMouseButton(e)) {
			    		f.remove(plusPlayer);f.remove(minusPlayer);
			    		f.remove(playerCount);f.remove(play); f.remove(load); f.remove(prevWinner);
			    		GameLoop.load(f);
				    }
			    }
			});
		}
	}
	
	/**
     * Retrieves an array of all JLabels used in the menu.
     *
     * @return an array of all JLabel components
     */
	public static JLabel[] getJLabels() {
		return jl;
	}
	
	/**
     * Retrieves an array of all JButtons used in the menu.
     *
     * @return an array of all JButton components
     */
	public static JButton[] getJButtons() {
		return jb;
	}
}
