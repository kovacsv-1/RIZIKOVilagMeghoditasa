import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 * The SideMenu class handles the right-side menu GUI, including player info,
 * card selection, and game control buttons.
 */
public class SideMenu {

	private static JLabel[] labels; //array of all JLabels in the menu (for testing)
	private static JButton[] buttons; //array of all JButtons on the menu (for testing)
	private static DefaultTableModel cardSelectModel; //model of the JTable representing the current player's cards
	private static int state = 0; //state of the menu (0: handing in cards, 1: end war phase, 2: end turn)
	
	/**
     * Initializes the side menu and adds its components to the provided JFrame.
     *
     * @param f the JFrame to which the menu components are added.
     */
	public static void init(JFrame f) {
		state = 0;
		labels = new JLabel[2];
		for (int i = 0; i < 2; ++i) {
			labels[i] = new JLabel();
			labels[i].setBounds(1640, i * 90, 1920 - 1640, 90);
			labels[i].setHorizontalAlignment(JLabel.CENTER);
			labels[i].setVisible(true);
			labels[i].setOpaque(true);
			labels[i].setLayout(null);
			f.add(labels[i]);
		}
		labels[1].setText("KÁRTYÁK");
		Object coloumn_names[] = {"TÍPUS","TERÜLET","KIVÁLASZTÁS"};
		cardSelectModel = new DefaultTableModel(coloumn_names, 5){
		      /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
		      public boolean isCellEditable(int row, int column)
		      {
		          return (getColumnName(column).equals("KIVÁLASZTÁS"));
		      }

		      public Class<?> getColumnClass(int columnIndex)
		      {
		          if(getColumnName(columnIndex).equals("KIVÁLASZTÁS"))
		              return Boolean.class;
		          return super.getColumnClass(columnIndex);
		      }     
		  };
		JTable cardSelect = new JTable(cardSelectModel);
		cardSelect.setLayout(null);
		cardSelect.setRowHeight(90);
		JScrollPane scrollPane = new JScrollPane(cardSelect);
	    scrollPane.setBounds(1640, 180, 1920 - 1640, 540);
	    cardSelect.getTableHeader().setPreferredSize(new Dimension(1920-1640, 90));
	    for (int i = 0; i < cardSelect.getColumnModel().getColumnCount(); i++) {
            TableColumn column = cardSelect.getColumnModel().getColumn(i);
            column.setResizable(false);
        }
	    cardSelect.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
	    cardSelect.getTableHeader().setReorderingAllowed(false);
		f.add(scrollPane);
		buttons = new JButton[4];
		for (int i = 0; i < 4; ++i) {
			buttons[i] = new JButton();
			buttons[i].setBounds(1640, 720 + i * 90, 1920 - 1640, 90);
			buttons[i].setVisible(true);
			buttons[i].setOpaque(true);
			buttons[i].setLayout(null);
			f.add(buttons[i]);
		}
		buttons[0].setText("KÁRTYÁK BEVÁLTÁSA");
		buttons[1].setText("MENTÉS");
		buttons[2].setText("VISSZA A FŐMENÜBE");
		buttons[3].setText("KILÉPÉS");
		setButtons(f);
	}
	
	/**
     * Updates the side menu with the current player's details.
     *
     * @param f the JFrame containing the menu.
     */
	public static void update(JFrame f) {
		state = 0;
		switch(GameLoop.getCurrentPlayer().getColour()) {
		case 0:
			labels[0].setText("ZÖLD");
			break;
		case 1:
			labels[0].setText("KÉK");
			break;
		case 2:
			labels[0].setText("PIROS");
			break;
		case 3:
			labels[0].setText("SÁRGA");
			break;
		case 4:
			labels[0].setText("FEKETE");
			break;
		case 5:
			labels[0].setText("FEHÉR");
			break;
		}
		ArrayList<Card> cards = GameLoop.getCurrentPlayer().getCards();
		for (int i = 0; i < 5; ++i) {
			for (int j = 0; j < 3; ++j) {
				cardSelectModel.setValueAt(null, i, j);
			}
		}
		if (cards != null) {
			for (int i = 0; i < cards.size(); ++i) {
				cardSelectModel.setValueAt(cards.get(i).getType(), i, 0);
				cardSelectModel.setValueAt(cards.get(i).getTerritory(), i, 1);
				cardSelectModel.setValueAt(false, i, 2);
			}
		}
		setButtons(f);
	}
	
	/**
     * Configures the button listeners based on the current menu state. (at the start of a turn)
     *
     * @param f the JFrame containing the menu.
     */
	private static void setButtons(JFrame f) {
		for (int i = 0; i < 4; ++i) {
			MouseListener[] ml = buttons[i].getMouseListeners();
			for (MouseListener m : ml) {
				buttons[i].removeMouseListener(m);
			}
		}
		buttons[0].setText("KÁRTYÁK BEVÁLTÁSA");
		buttons[0].addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent  e) {
		    	if (SwingUtilities.isLeftMouseButton(e)) {
		    		int selected = 0;
	    			ArrayList<Card> playersCards = GameLoop.getCurrentPlayer().getCards();
		    		for (int i = 0; i < 5; ++i) {
		    			if (cardSelectModel.getValueAt(i, 2) != null && (boolean) cardSelectModel.getValueAt(i, 2)) {
		    				if (playersCards == null || i >= playersCards.size()) {
		    					return;
		    				}
		    				selected++;
		    			}
		    		}
		    		if (selected == 3 && playersCards != null && playersCards.size() >= 3) {
		    			int[] selectedCardIndices = new int[3];
		    			int place = 0;
			    		for (int i = 0; i < playersCards.size(); ++i) {
			    			if ((boolean) cardSelectModel.getValueAt(i, 2)) {
			    				selectedCardIndices[place] = i;
			    				++place;
			    			}
			    		}
			    		Card[] cardsToCheck = new Card[3];
			    		for (int i = 0; i < 3; ++i) {
			    			cardsToCheck[i] = playersCards.get(selectedCardIndices[i]);
			    		}
			    		if (checkCards(cardsToCheck)) {
			    			GameLoop.getCurrentPlayer().setHeldUnits(GameLoop.getCurrentPlayer().getHeldUnits() + GameLoop.getCardValue());
			    			for (int i = 0; i < 3; ++i) {
			    				playersCards.remove(cardsToCheck[i]);
			    			}
			    			update(f);
			    		}
		    		}
			    }
		    }
		});
		buttons[1].addMouseListener(new MouseAdapter() {
	    @Override
	    public void mousePressed(MouseEvent  e) {
	    	if (SwingUtilities.isLeftMouseButton(e)) {
	    		try {
					GameLoop.save();
				} catch (IOException e1) {
					e1.printStackTrace();
				}
		    }
	    }
	});
		buttons[2].addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent  e) {
		    	if (SwingUtilities.isLeftMouseButton(e)) {
		    		f.setVisible(false);
					Menu.menu(null);
					f.dispose();
			    }
		    }
		});
		buttons[3].addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent  e) {
		    	if (SwingUtilities.isLeftMouseButton(e)) {
		    		f.dispatchEvent(new WindowEvent(f, WindowEvent.WINDOW_CLOSING));
			    }
		    }
		});	
	}
	
	/**
     * Processes the logic for exchanging cards for units.
     *
     * @param cards the selected cards to check for eligibility.
     */
	private static boolean checkCards (Card[] cards) {
		int cardvalue = 1;
		Territory[] territories = GameLoop.getTerritories();
		for (int i = 0; i < 3; ++i) {
			cardvalue *= cards[i].getType();
		}
		if (cardvalue == 0 || cardvalue == 1 || cardvalue == 6 || cardvalue == 8 || cardvalue == 27) {
			for (int i = 0; i < 3; ++i) {
				for (int j =  0; j < territories.length; ++j) {
					if (cards[i].getTerritory() == territories[j].getName() && territories[j].getColour() == GameLoop.getCurrentPlayer().getColour()) {
						territories[j].setUnits(territories[j].getUnits() + 2);
					}
				}
			}
			return true;
		}
		return false;
	}
	
	/**
	 * Sets behaviour to end the war phase on the click of the to JButton.
	 */
	public static void setMobilize() {
		state = 1;
		MouseListener[] ml = buttons[0].getMouseListeners();
		for (MouseListener m : ml) {
			buttons[0].removeMouseListener(m);
		}
		buttons[0].setText("ÁTCSOPORTOSÍTÁS");
		buttons[0].addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent  e) {
		    	if (SwingUtilities.isLeftMouseButton(e)) {
		    		GameLoop.mobilize();
			    }
		    }
		});
	}

	/**
	 * Sets behaviour to end the turn on the click of the to JButton, ends the game if there is only one player left.
	 */
	public static void setEndTurn() {
		state = 2;
		MouseListener[] ml = buttons[0].getMouseListeners();
		for (MouseListener m : ml) {
			buttons[0].removeMouseListener(m);
		}
		buttons[0].setText("KÖR VÉGE");
		buttons[0].addMouseListener(new MouseAdapter() {
		    @Override
		    public void mousePressed(MouseEvent  e) {
		    	if (SwingUtilities.isLeftMouseButton(e)) {
		    		//check if game is over
		    		int winner = GameLoop.getCurrentPlayer().getColour();
		    		for (Territory t : GameLoop.getTerritories()) {
		    			if (t.getColour() != winner) {
		    				GameLoop.startOfTurn();
		    				return;
		    			}
		    		}
		    		Menu.menu(labels[0].getText() + " NYERT");
			    }
		    }
		});
	}
	

	/**
	 * Retrieves the state of the menu.
	 * 
	 * @return the current state of the menu
	 */
	public static int getState() {
		return state;
	}

	/**
     * Retrieves an array of all JButtons used in the menu.
     *
     * @return an array of all JButton components
     */
	public static JButton[] getJButtons() {
		return buttons;
	}

	/**
     * Retrieves the model for the JTable representing the player's cards.
     *
     * @return the model for the JTable representing the player's cards
     */
	public static DefaultTableModel getTableModel() {
		return cardSelectModel;
	}
}
