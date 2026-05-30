import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Scanner;
import javax.swing.*;

/**
 * The GameLoop class manages the main game logic, including loading game data, 
 * managing player turns, handling game events, and facilitating player actions 
 * such as placing units, reinforcing territories, and initiating battles.
 */
public class GameLoop {
	private static Territory[] territories; //array of all territories on the game board
	private static Player[] players; //array of the game's players
	private static int currentPlayer; //place of current player in the turn order
	private static JComboBox<String> dropDownMenu; //the drop down menu which triggers a lot of the game's logic
	private static int cardValue; //the units awarded to the next player exchanging cards
	private static ArrayList<Card> deck; //the deck of cards
	private static Random r; //a random number generator with which dice rolls are simulated
	private static boolean[] ignoreEvents = {false, false, false, false}; //array of booleans to ensure dropDownMenu's bahaviour is safe
	private static JFrame f; //the JFrame the program draws on
	
	/**
     * Loads territory data from files (territoryData.xml; neighbourData.xml) to initialize the game board and set neighboring relationships.
     *
     * @param bkg the background label associated with the game board.
     */
	private static void loadTerritories(JLabel bkg) {
		Scanner in;
		try {
			in = new Scanner(new FileReader("territoryData.xml"));
			in.useDelimiter(System.getProperty("line.separator"));
			for (int i = 0; i < GameLoop.territories.length; ++i) {
				if (in.hasNext())
					GameLoop.territories[i] = new Territory(in.next(), f, bkg);
			}
			in.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		try {
			in = new Scanner(new FileReader("neighbourData.xml"));
			in.useDelimiter(System.getProperty("line.separator"));
			for (int i = 0; i < GameLoop.territories.length; ++i) {
				if (in.hasNext())
					GameLoop.territories[i].setNeighbours(territories, in.next());
			}
			in.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
	}
	
	/**
     * Loads card data from a file (cardDate.xml) to initialize the game's deck of cards and shuffles the deck.
     */
	private static void loadCards() {
		deck = new ArrayList<Card>();
		Scanner in;
		try {
			in = new Scanner(new FileReader("cardData.xml"));
			in.useDelimiter(System.getProperty("line.separator"));
			for (int i = 0; i < GameLoop.territories.length + 2; ++i) { //1 for every territory and 2 wildcards
				if (in.hasNext())
					deck.add(new Card(in.next()));
			}
			in.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		Collections.shuffle(deck);
	}
	
	/**
     * Enables players to place their initial units on empty territories during the setup phase. One at a time, in turn order.
     * Once all territories are controlled, calls placeMore()
     */
	private static void placeUnits() {
		for (int i = 0; i < GameLoop.territories.length; ++i) {
			int indexref = i;
			MouseListener[] ml = GameLoop.territories[i].getJButton().getMouseListeners();
			for (MouseListener m : ml) {
				GameLoop.territories[i].getJButton().removeMouseListener(m);
			}
			GameLoop.territories[i].getJButton().addMouseListener(new MouseAdapter() {
			    @Override
			    public void mousePressed(MouseEvent  e) {
			    	if (SwingUtilities.isLeftMouseButton(e) && GameLoop.territories[indexref].getUnits() == 0) {
    					dropDownMenu.removeAllItems();
		    			dropDownMenu.removeAll();
			    		GameLoop.territories[indexref].addUnits(1);
			    		GameLoop.players[GameLoop.currentPlayer].removeUnits(1);
			    		GameLoop.territories[indexref].setColour(GameLoop.players[GameLoop.currentPlayer].getColour());
			    		GameLoop.currentPlayer = (GameLoop.currentPlayer + 1) % GameLoop.players.length;
			    		SideMenu.update(f);
			    		GameLoop.territories[indexref].setText();
			    		boolean hasEmpty = false;
			    		for (int i = 0; i < GameLoop.territories.length; ++i) {
			    			if (GameLoop.territories[i].getUnits() == 0) {
			    				hasEmpty = true;
			    				break;
			    			}
			    		}
			    		if (!hasEmpty) {
			    			GameLoop.placeMore();
			    		}
				    }
			    }
			});
		}
	}
	
	/**
     * Allows players to place additional units on their owned territories after the initial placement. One at a time, in turn order.
     * Once all players run out of their initial units starts the first turn.
     */
	private static void placeMore() {
		for (int i = 0; i < territories.length; ++i) {
			territories[i].removeListener();
			int indexref = i;
			territories[i].getJButton().addMouseListener(new MouseAdapter() {
			    @Override
			    public void mousePressed(MouseEvent  e) {
			    	if (SwingUtilities.isLeftMouseButton(e)) {
    					dropDownMenu.removeAllItems();
		    			dropDownMenu.removeAll();
			    		if (players[currentPlayer].getColour() == territories[indexref].getColour()) {
			    			players[currentPlayer].removeUnits(1);
			    			territories[indexref].addUnits(1);
			    			territories[indexref].setText();
			    			currentPlayer = (currentPlayer + 1) % players.length;
			    			SideMenu.update(f);
				    		while (players[currentPlayer].getHeldUnits() == 0) {
				    			currentPlayer = (currentPlayer + 1) % players.length;
				    			SideMenu.update(f);
				    			if (players[currentPlayer].getColour() == territories[indexref].getColour()) {
				    				startOfTurn();
				    			}
				    		}
			    		}
				    }
			    }
			});
		}
	}
	
	/**
	 * Manages the operations at the start of a player's turn.
	 * Checks if the current player should receive a card from the deck,
	 * resets the player's conquered state, updates the game state for the
	 * next player, and starts reinforcements phase.
	 */
	public static void startOfTurn() {
		if (players[currentPlayer].getConquered() && deck.size() > 0) {
			if (players[currentPlayer].addCard(deck.get(0))) {
				deck.remove(0);
			}
		}
		players[currentPlayer].setConquered(false);
		boolean out = true;
		while (out) {
			currentPlayer = (currentPlayer + 1) % players.length;
			for (Territory t : territories) {
				if (t.getColour() == players[currentPlayer].getColour()) {
					out = false;
					break;
				}
			}
		}
		SideMenu.update(f);
		players[currentPlayer].unitsToAdd(territories);
		reinforcements();
	}
	
	/**
	 * Sets up the reinforcement phase for the current player.
	 * Adds event listeners to each territory allowing the player to reinforce
	 * territories they control by calling reinforce().
	 */
	private static void reinforcements() {
		for (int i = 0; i < territories.length; ++i) {
			territories[i].removeListener();
			int indexref = i;
			territories[i].getJButton().addMouseListener(new MouseAdapter() {
			    @Override
			    public void mousePressed(MouseEvent  e) {
			    	if (SwingUtilities.isLeftMouseButton(e)) {
		    			dropDownMenu.removeAll();
    					dropDownMenu.removeAllItems();
    					ItemListener[] I = dropDownMenu.getItemListeners();
    					for (int i = 0; i < I.length; ++i) dropDownMenu.removeItemListener(I[i]);
    					for (int i = 0; i < 4; ++i) {
    						ignoreEvents[i] = false;
    					}
			    		if (players[currentPlayer].getColour() == territories[indexref].getColour()) {
			    			dropDownMenu.removeAll();
	    					dropDownMenu.removeAllItems();
	    					ItemListener[] I1 = dropDownMenu.getItemListeners();
	    					for (int i = 0; i < I1.length; ++i) dropDownMenu.removeItemListener(I1[i]);
		    				dropDownMenu.addItem("MEGERŐSÍTÉS");
			    			for (int i = 0; i <= players[currentPlayer].getHeldUnits(); ++i) {
			    				dropDownMenu.addItem(String.valueOf(i));
			    			}
			    			dropDownMenu.setVisible(true);
			    			dropDownMenu.setBounds(territories[indexref].getX(), territories[indexref].getY(), 250, 30);
			    			dropDownMenu.doLayout();
			    			reinforce(indexref);
			    		}
				    }
			    }
			});
		}
	}
	
	/**
	 * Handles reinforcement logic for a specific territory.
	 * Updates the number of units in the selected territory based on the player's choice.
	 * If player is out of reinforcements calls war().
	 *
	 * @param indexref the index of the territory to reinforce.
	 */
	private static void reinforce(int indexref) {
		dropDownMenu.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
            	if (ignoreEvents[0]) {
            		return;
            	}
            	if (e.getStateChange() == ItemEvent.SELECTED && ((String) dropDownMenu.getSelectedItem()).chars().allMatch( Character::isDigit )) {
                	ignoreEvents[0] = true;
					String selected = (String) dropDownMenu.getSelectedItem();
					int amount = Integer.parseInt(selected);
					players[currentPlayer].setHeldUnits(players[currentPlayer].getHeldUnits() - amount);
					territories[indexref].addUnits(amount);
					territories[indexref].setText();
					dropDownMenu.removeAll();
					dropDownMenu.removeAllItems();
	    			dropDownMenu.setVisible(false);
                	ignoreEvents[0] = false;
                	if (players[currentPlayer].getHeldUnits() == 0) {
                		war();
                	}
				}
            }});
	}
	
	/**
	 * Initiates the war phase of the game.
	 * Sets up event listeners for territories to enable the current player
	 * to select and attack opposing territories.
	 */
	private static void war() {
		SideMenu.setMobilize();
		for (int i = 0; i < territories.length; ++i) {
			territories[i].removeListener();
			int indexref = i;
			territories[i].getJButton().addMouseListener(new MouseAdapter() {
			    @Override
			    public void mousePressed(MouseEvent  e) {
			    	if (SwingUtilities.isLeftMouseButton(e)) {
		    			dropDownMenu.removeAll();
    					dropDownMenu.removeAllItems();
    					ItemListener[] I = dropDownMenu.getItemListeners();
    					for (int i = 0; i < I.length; ++i) dropDownMenu.removeItemListener(I[i]);
    					for (int i = 0; i < 4; ++i) {
    						ignoreEvents[i] = false;
    					}
			    		Territory[] options = territories[indexref].getOpposingNeighbours();
			    		if (players[currentPlayer].getColour() == territories[indexref].getColour() && options.length > 0) {
			    			String[] optionNames = new String[options.length];
			    			dropDownMenu.removeAll();
	    					dropDownMenu.removeAllItems();
	    					ItemListener[] I1 = dropDownMenu.getItemListeners();
	    					for (int i = 0; i < I1.length; ++i) dropDownMenu.removeItemListener(I1[i]);
		    				dropDownMenu.addItem("HOVA TÁMADSZ");
			    			for (int i = 0; i < options.length; ++i) {
			    				optionNames[i] = options[i].getName();
			    				dropDownMenu.addItem(optionNames[i]);
			    			}
			    			dropDownMenu.setVisible(true);
			    			dropDownMenu.setBounds(territories[indexref].getX(), territories[indexref].getY(), 250, 30);
			    			dropDownMenu.doLayout();
			    			selectTarget(indexref, options);
			    		}
				    }
			    }
			});
		}
	}
	
	/**
	 * Handles the process of selecting a target territory to attack.
	 * Presents a dropdown menu of valid targets based on the player's selected territory.
	 *
	 * @param indexref the index of the attacking territory.
	 * @param options  the list of neighboring opposing territories.
	 */
	private static void selectTarget(int indexref, Territory[] options) {
		dropDownMenu.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
            	if (ignoreEvents[0]) {
            		return;
            	}
            	if (e.getStateChange() == ItemEvent.SELECTED && !"HOVA TÁMADSZ".equals((String) dropDownMenu.getSelectedItem())) {
                	ignoreEvents[0] = true;
					String selected = (String) dropDownMenu.getSelectedItem();
					int len = 3;
					if (territories[indexref].getUnits() <= len) {
						len = territories[indexref].getUnits() - 1;
					}
					dropDownMenu.removeAll();
					dropDownMenu.removeAllItems();
					ItemListener[] I = dropDownMenu.getItemListeners();
					for (int i = 0; i < I.length; ++i) dropDownMenu.removeItemListener(I[i]);
    				dropDownMenu.addItem("HÁNY EGYSÉGGEL");
	    			for (int i = 1; i <= len; ++i) {
	    				dropDownMenu.addItem(String.valueOf(i));
	    			}
	    			dropDownMenu.setVisible(true);
	    			dropDownMenu.doLayout();
                	ignoreEvents[0] = false;
	    			selectAttackerAmount(indexref, options, selected);
				}
            }});
	}
	
	/**
	 * Handles the process of selecting the number of units to attack with.
	 * Updates the dropdown menu to display valid options for the number of units.
	 *
	 * @param indexref the index of the attacking territory.
	 * @param options  the list of neighboring opposing territories.
	 * @param selected the name of the selected target territory.
	 */
	private static void selectAttackerAmount(int indexref, Territory[] options, String selected) {
		dropDownMenu.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
            	if (ignoreEvents[1]) {
            		return;
            	}
            	if (e.getStateChange() == ItemEvent.SELECTED && ((String) dropDownMenu.getSelectedItem()).chars().allMatch( Character::isDigit )) {
                	ignoreEvents[1] = true;
					int attacking = Integer.parseInt((String) dropDownMenu.getSelectedItem());
					int len = 2;
					Territory target = null;
					for (int i = 0; i < options.length; ++i) {
	    				if (selected.equals(options[i].getName())) {
	    					target = options[i];
	    					break;
	    				}
	    			}
					if (target.getUnits() < len) {
						len = target.getUnits();
					}
					dropDownMenu.removeAll();
					dropDownMenu.removeAllItems();
					ItemListener[] I = dropDownMenu.getItemListeners();
					for (int i = 0; i < I.length; ++i) dropDownMenu.removeItemListener(I[i]);
    				dropDownMenu.addItem("MENNYIVEL VÉDEKEZNEK");
	    			for (int i = 1; i <= len; ++i) {
	    				dropDownMenu.addItem(String.valueOf(i));
	    			}
	    			dropDownMenu.setVisible(true);
	    			dropDownMenu.doLayout();
                	ignoreEvents[1] = false;
	    			selectDefenderAmount(indexref, target, attacking);
				}
            	ignoreEvents[1] = false;
            }});
	}
	
	/**
	 * Handles the process of selecting the number of units the defender will use.
	 * Updates the dropdown menu to display valid options for the number of defending units.
	 *
	 * @param indexref  the index of the attacking territory.
	 * @param target    the target territory being attacked.
	 * @param attacking the number of units being used to attack.
	 */
	private static void selectDefenderAmount(int indexref, Territory target, int attacking) {
		dropDownMenu.addItemListener((ItemListener) new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
            	if (ignoreEvents[2]) {
            		return;
            	}
            	ignoreEvents[2] = true;
            	if (e.getStateChange() == ItemEvent.SELECTED && ((String) dropDownMenu.getSelectedItem()).chars().allMatch( Character::isDigit )) {
					int defending = Integer.parseInt((String) dropDownMenu.getSelectedItem());
					dropDownMenu.removeAll();
					dropDownMenu.removeAllItems();
					ItemListener[] I = dropDownMenu.getItemListeners();
					for (int i = 0; i < I.length; ++i) dropDownMenu.removeItemListener(I[i]);
					int survivors = territories[indexref].attack(target, attacking, defending, r);
					dropDownMenu.setVisible(false);
					if (target.getUnits() <= 0) {
						players[currentPlayer].setConquered(true);
						marchingIn(indexref, target, survivors);
					}
				}
            	ignoreEvents[2] = false;
            }});
	}
	
	/**
	 * Handles the marching-in phase when a territory is conquered.
	 * Allows the player to move units from the attacking territory into the newly conquered one.
	 *
	 * @param indexref  the index of the attacking territory.
	 * @param target    the newly conquered territory.
	 * @param attacking the number of units who survived the attack.
	 */
	private static void marchingIn(int indexref, Territory target, int attacking) {
		dropDownMenu.addItem("BEVONULÓ EGYSÉGEK");
		for (int i = attacking; i < territories[indexref].getUnits(); ++i) {
			dropDownMenu.addItem(String.valueOf(i));
		}
		dropDownMenu.setVisible(true);
		dropDownMenu.doLayout();
		dropDownMenu.addItemListener((ItemListener) new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
            	if (ignoreEvents[3]) {
            		return;
            	}
            	ignoreEvents[3] = true;
            	if (e.getStateChange() == ItemEvent.SELECTED && ((String) dropDownMenu.getSelectedItem()).chars().allMatch( Character::isDigit )) {
					int marching = Integer.parseInt((String) dropDownMenu.getSelectedItem());
					dropDownMenu.removeAll();
					dropDownMenu.removeAllItems();
					ItemListener[] I = dropDownMenu.getItemListeners();
					for (int i = 0; i < I.length; ++i) dropDownMenu.removeItemListener(I[i]);
					target.setColour(territories[indexref].getColour());
					target.setUnits(marching);
					territories[indexref].addUnits(-marching);
					target.setText();
					territories[indexref].setText();
					dropDownMenu.setVisible(false);;
				}
            	ignoreEvents[3] = false;
            }});
	}
	
	/**
	 * Initiates the "mobilize" phase of the game, allowing active player to redistribute units.
	 * Configures territories to respond to user interaction and setup for unit transfer.
	 * Sets the SideMenu's behaviour to end the current turn in case the player doesn't want to redistribute units.
	 */
	public static void mobilize() {
		SideMenu.setEndTurn();
		for (int i = 0; i < territories.length; ++i) {
			territories[i].removeListener();
			int indexref = i;
			territories[i].getJButton().addMouseListener(new MouseAdapter() {
			    @Override
			    public void mousePressed(MouseEvent  e) {
			    	if (SwingUtilities.isLeftMouseButton(e) && players[currentPlayer].getColour() == territories[indexref].getColour()) {
		    			dropDownMenu.removeAll();
    					dropDownMenu.removeAllItems();
    					ItemListener[] I = dropDownMenu.getItemListeners();
    					for (int i = 0; i < I.length; ++i) dropDownMenu.removeItemListener(I[i]);
    					for (int i = 0; i < 4; ++i) {
    						ignoreEvents[i] = false;
    					}
    					ArrayList<Territory> reachable = new ArrayList<>();
			    		territories[indexref].getReachable(reachable);
			    		if (reachable.size() > 1) {
			    			String[] optionNames = new String[reachable.size() - 1];
			    			dropDownMenu.removeAll();
	    					dropDownMenu.removeAllItems();
	    					ItemListener[] I1 = dropDownMenu.getItemListeners();
	    					for (int i = 0; i < I1.length; ++i) dropDownMenu.removeItemListener(I1[i]);
		    				dropDownMenu.addItem("HOVA");
			    			for (int i = 1; i < reachable.size(); ++i) {
			    				optionNames[i - 1] = reachable.get(i).getName();
			    				dropDownMenu.addItem(optionNames[i - 1]);
			    			}
			    			dropDownMenu.setVisible(true);
			    			dropDownMenu.setBounds(territories[indexref].getX(), territories[indexref].getY(), 250, 30);
			    			dropDownMenu.doLayout();
			    			sendUnits(indexref, reachable);
			    		}
				    }
			    }
			});
		}
	}
	
	/**
	 * Handles the selection of the destination territory during the mobilization phase.
	 * Updates the dropdown menu with reachable territories and sets up event listeners.
	 *
	 * @param indexref   the index of the source territory
	 * @param reachable  the list of reachable territories
	 */
	private static void sendUnits(int indexref, ArrayList<Territory> reachable) {
		dropDownMenu.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
            	if (ignoreEvents[0]) {
            		return;
            	}
            	if (e.getStateChange() == ItemEvent.SELECTED && !"HOVA".equals((String) dropDownMenu.getSelectedItem())) {
                	ignoreEvents[0] = true;
					String selected = (String) dropDownMenu.getSelectedItem();
					Territory target = null;
					for (Territory t : reachable) {
						if (t.getName().equals(selected)) {
							target = t;
						}
					}
					if (target == null) {
						return;
					}
					int len = territories[indexref].getUnits() - 1;
					dropDownMenu.removeAll();
					dropDownMenu.removeAllItems();
					ItemListener[] I = dropDownMenu.getItemListeners();
					for (int i = 0; i < I.length; ++i) dropDownMenu.removeItemListener(I[i]);
    				dropDownMenu.addItem("HÁNY EGYSÉGGEL");
	    			for (int i = 1; i <= len; ++i) {
	    				dropDownMenu.addItem(String.valueOf(i));
	    			}
	    			dropDownMenu.setVisible(true);
	    			dropDownMenu.doLayout();
                	ignoreEvents[0] = false;
	    			selectReinforcementAmount(indexref, target);
				}
            }});
	}
	
	/**
	 * Handles the selection of the number of units to reinforce a target territory.
	 * Updates the unit counts for both the source and target territories.
	 *
	 * @param indexref the index of the source territory
	 * @param target   the target territory to reinforce
	 */
	private static void selectReinforcementAmount(int indexref, Territory target) {
		dropDownMenu.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
            	if (ignoreEvents[1]) {
            		return;
            	}
            	if (e.getStateChange() == ItemEvent.SELECTED && ((String) dropDownMenu.getSelectedItem()).chars().allMatch( Character::isDigit )) {
                	ignoreEvents[1] = true;
					int amount = Integer.parseInt((String) dropDownMenu.getSelectedItem());
					dropDownMenu.removeAll();
					dropDownMenu.removeAllItems();
					ItemListener[] I = dropDownMenu.getItemListeners();
					for (int i = 0; i < I.length; ++i) dropDownMenu.removeItemListener(I[i]);
                	ignoreEvents[1] = false;
                	territories[indexref].setUnits(territories[indexref].getUnits() - amount);
                	target.setUnits(target.getUnits() + amount);
	    			startOfTurn();
				}
            	ignoreEvents[1] = false;
            }});
	}
	
	/**
	 * Main game loop initializer. Sets up the game state, initializes players and territories,
	 * and starts the game with unit placement.
	 *
	 * @param f           the main JFrame window for the game
	 * @param playerCount the number of players in the game
	 */
	public static void Loop(JFrame f, int playerCount) {
		GameLoop.territories = new Territory[42];
		GameLoop.dropDownMenu = new JComboBox<String>();
		GameLoop.players = null;
		GameLoop.currentPlayer = 0;
		GameLoop.cardValue = 2;
		GameLoop.r = new Random();
		GameLoop.players = new Player[playerCount];
		GameLoop.f = f;
		f.setSize(1920, 1080);
		f.setResizable(false);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(null);
		f.setVisible(true);
		for (int i = 0; i < playerCount; ++i) players[i] = new Player(i, 20 + 5 * (6 - playerCount));
		f.getContentPane().removeAll();
		ImageIcon background = new ImageIcon(GameLoop.class.getResource("RISK.png"));
		JLabel bkg = new JLabel(background);
		SideMenu.init(f);
		bkg.setBounds(0, 0, 1640, 1080);
		f.add(bkg);
		loadTerritories(bkg);
		loadCards();
		bkg.add(dropDownMenu);
		SideMenu.update(f);
		f.repaint();
		placeUnits();
		return;
	}
	
	/**
	 * Retrieves the current card value, incrementing it based on predefined rules.
	 * 
	 * @return the updated card value
	 */
	public static int getCardValue() {
		if (cardValue < 10) {
			cardValue += 2;
		}
		else if (cardValue < 60) {
			cardValue += 5;
		}
		return cardValue;
	}
	
	/**
	 * Returns the array of all territories in the game.
	 *
	 * @return an array of {@link Territory} objects
	 */
	public static Territory[] getTerritories() {
		return territories;
	}
	
	/**
	 * Returns the player whose turn is currently active.
	 * 
	 * @return the {@link Player} object representing the current player
	 */
	public static Player getCurrentPlayer() {
		return players[currentPlayer];
	}
	
	/**
	 * Returns the dropdown menu component used for player actions. (mostly for testing)
	 * 
	 * @return the {@link JComboBox} dropdown menu
	 */
	public static JComboBox<String> getDropDownMenu() {
		return dropDownMenu;
	}
	
	/**
	 * Saves the current game state to a file (saveData.xml) for future loading.
	 * Includes player data, territory data, and game phase information.
	 * 
	 * @throws IOException if an error occurs while writing to the file
	 */
	public static void save() throws IOException {
		FileWriter fw = new FileWriter("saveData.xml");
		fw.write(String.valueOf(players.length));
		fw.write("\n");
		for (int i = 0; i < players.length; ++i)
			fw.write(players[i].toString());
		fw.write(currentPlayer + "\n");
		fw.write(cardValue + "\n");
		if (deck != null) {
			fw.write(deck.size() + "\n");
			for (int i = 0; i < deck.size(); ++i)
				fw.write(deck.get(i).toString() + "\n");
		}
		else {
			fw.write("0\n");
		}
		fw.write(territories.length + "\n"); //ez mindig 42
		for (int i = 0; i < territories.length; ++i)
			fw.write(territories[i].toString() + "\n");
		fw.write(String.valueOf(SideMenu.getState()));
		fw.close();
	}
	
	/**
	 * Loads a previously saved game state from a file (saveData.xml).
	 * Initializes the game window, players, territories, and game phase from the file data.
	 * 
	 * @param f the main JFrame window for the game
	 */
	public static void load(JFrame f) {
		GameLoop.territories = new Territory[42];
		GameLoop.dropDownMenu = new JComboBox<String>();
		GameLoop.players = null;
		GameLoop.r = new Random();
		GameLoop.f = f;
		f.setSize(1920, 1080);
		f.setResizable(false);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(null);
		f.setVisible(true);
		f.getContentPane().removeAll();
		ImageIcon background = new ImageIcon(GameLoop.class.getResource("RISK.png"));
		JLabel bkg = new JLabel(background);
		SideMenu.init(f);
		bkg.setBounds(0, 0, 1640, 1080);
		f.add(bkg);
		loadTerritories(bkg);
		loadCards();
		bkg.add(dropDownMenu);
		deck = new ArrayList<Card>();
		Scanner in;
		try {
			in = new Scanner(new FileReader("saveData.xml"));
			in.useDelimiter("\n");
			int playerAmount = Integer.parseInt(in.next());
			players = new Player[playerAmount];
			for (int i = 0; i < playerAmount; ++i) {
				String[] dat = in.next().strip().split(";");
				players[i] = new Player(Integer.valueOf(dat[0]), Integer.valueOf(dat[1]));
				players[i].setConquered(Boolean.parseBoolean(dat[2]));
				int cards = Integer.parseInt(in.next());
				for (int e = 0; e < cards; ++e)
					players[i].addCard(new Card(in.next()));
			}
			currentPlayer = Integer.parseInt(in.next());
			cardValue = Integer.parseInt(in.next());
			int deckSize = Integer.parseInt(in.next());
			for (int i = 0; i < deckSize; ++i) {
				deck.add(new Card(in.next()));
			}
			int territoryAmount = Integer.parseInt(in.next());
			for (int i = 0; i < territoryAmount; ++i) {
				String[] dat = in.next().strip().split(";");
				territories[i].setColour(Integer.parseInt(dat[1]));
				territories[i].setUnits(Integer.parseInt(dat[0]));
			}
			int sideMenuState = Integer.parseInt(in.next());
			SideMenu.update(f);
			switch (sideMenuState) {
			case 0:
				boolean br = false;
				for (int i = 0; i < territories.length; ++i) {
					if (territories[i].getUnits() == 0) {
						placeUnits();
						br = true;
					}
				}
				if (br) {
					break;
				}
				boolean oneHasUnits = false;
				for (int i = 0; i < players.length; ++i) {
					if (players[i].getHeldUnits() > 0) {
						if (oneHasUnits) {
							placeMore();
							br = true;
						}
						else {
							oneHasUnits = true;
						}
					}
				}
				if (br) {
					break;
				}
				SideMenu.update(f);
				reinforcements();
				break;
			case 1:
				war();
				break;
			case 2:
				mobilize();
				break;
			}
			in.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		for (int i = 0; i < territories.length; ++i) {
			if (territories[i].getUnits() > 0) {
				territories[i].setText();
			}
		}
		f.repaint();
	}
}
