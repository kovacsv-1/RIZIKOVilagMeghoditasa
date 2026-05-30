import java.util.ArrayList;

/**
 * Represents a player in the game. A player is identified by a colour and has 
 * various attributes like the number of units they hold, if they conquered a territory this turn, 
 * and the cards they hold. The class provides methods to manage the player's 
 * state and interactions with the game.
 */
public class Player {
	
	private int colour; //colour of the player (its place in the round)
	private int heldUnits; //the number of units the player holds
	private ArrayList<Card> heldCards = new ArrayList<>(); //the cards held by the player
	private boolean conquered; //Indicates if the player has conquered a territory this turn
	
	/**
     * Default constructor initializing a player with default colour.
     */
	public Player() {
		this.colour = 0;
	}
	
	 /**
     * Constructor initializing a player with a specific coluor and initial units.
     *
     * @param c the colour identifier of the player
     * @param u the initial number of units the player holds
     */
	public Player(int c, int u) {
		this.colour = c;
		this.heldUnits = u;
	}
	
	/**
     * Calculates and adds the number of units the player should receive 
     * based on controlled territories and continents.
     *
     * @param territories an array of all territories in the game
     */
	public void unitsToAdd(Territory[] territories) {
		int ret = 0;
		int controlled = 0;
		for (int i = 0; i < territories.length; ++i) {
			if (territories[i].getColour() == colour) controlled++;
		}
		ret += controlled / 3;
		if (ret < 3) ret = 3;
		boolean controlsNA = true;
		for (int i = 0; i < 9; ++i) {
			if (territories[i].getColour() != colour) {
				controlsNA = false;
				break;
			}
		}
		if (controlsNA) ret += 5;
		boolean controlsSA = true;
		for (int i = 9; i < 13; ++i) {
			if (territories[i].getColour() != colour) {
				controlsSA = false;
				break;
			}
		}
		if (controlsSA) ret += 2;
		boolean controlsAF = true;
		for (int i = 13; i < 19; ++i) {
			if (territories[i].getColour() != colour) {
				controlsAF = false;
				break;
			}
		}
		if (controlsAF) ret += 3;
		boolean controlsEU = true;
		for (int i = 19; i < 26; ++i) {
			if (territories[i].getColour() != colour) {
				controlsEU = false;
				break;
			}
		}
		if (controlsEU) ret += 5;
		boolean controlsAUS = true;
		for (int i = 26; i < 30; ++i) {
			if (territories[i].getColour() != colour) {
				controlsAUS = false;
				break;
			}
		}
		if (controlsAUS) ret += 2;
		boolean controlsAS = true;
		for (int i = 40; i < territories.length; ++i) {
			if (territories[i].getColour() != colour) {
				controlsAS = false;
				break;
			}
		}
		if (controlsAS) ret += 7;
		heldUnits += ret;
	}
	
	/**
     * @return the colour identifier of the player
     */
	public int getColour() {
		return colour;
	}
	
	/**
     * @return the number of units the player holds
     */
	public int getHeldUnits() {
		return heldUnits;
	}
	
	/**
     * Sets the number of units the player holds.
     *
     * @param h the number of units to set
     */
	public void setHeldUnits(int h) {
		heldUnits = h;
	}
	
	/**
     * Removes a specified number of units from the player.
     *
     * @param i the number of units to remove
     */
	public void removeUnits(int i) {
		heldUnits -= i;
	}
	
	/**
     * @return true if the player has conquered a territory; false otherwise
     */
	public boolean getConquered() {
		return conquered;
	}
	
	/**
     * Sets the conquered status of the player.
     *
     * @param c the conquered status to set
     */
	public void setConquered(boolean c) {
		conquered = c;
	}
	
	/**
     * @return the list of cards held by the player
     */
	public ArrayList<Card> getCards() {
		return heldCards;
	}
	
	/**
     * Adds a card to the player's hand if they have fewer than 5 cards.
     *
     * @param card the card to add
     * @return true if card was added, false if player's hand was full 
     */
	public boolean addCard(Card card) {
		if (heldCards == null) {
			heldCards = new ArrayList<Card>();
		}
		if (heldCards.size() < 5) {
			heldCards.add(card);
			return true;
		}
		return false;
	}
	
	/**
     * @return a string representation of the player's attributes and held cards
     */
	public String toString() {
		String ret = new String();
		ret += colour + ";";
		ret += heldUnits + ";";
		ret += conquered + "\n";
		if (heldCards != null) {
			ret += heldCards.size() + "\n";
			for (int i = 0; i < heldCards.size(); ++i) {
				ret += heldCards.get(i).toString() + "\n";
			}
		}
		else {
			ret += "0\n";
		}
		return ret;
	}
}
