/**
 * Represents a card in the game. Each card is associated with a type and 
 * a specific territory. Cards can be exchanged for more units at the start of turn.
 */
public class Card {

	private int type; //the type of the card 0 = wildcard, 1 = infantry, 2 = cavalry, 3 = artillery
	private String territory; //the territory associated with the card

	/**
     * Constructs a Card object by parsing a string representation of the card.
     *
     * @param read the string representation of the card in the format "type;territory"
     */
	public Card(String read) {
		String[] dat = read.strip().split(";");
		type = Integer.parseInt(dat[0]);
		territory = dat[1];
	}
	
	/**
     * @return the type of the card
     */
	public int getType() {
		return type;
	}
	
	/**
     * @return the territory associated with the card
     */
	public String getTerritory() {
		return territory;
	}
	
	/**
     * @return a string representation of the card in the format "type;territory"
     */
	public String toString() {
		String ret = new String();
		ret += type + ";" + territory;
		return ret;
	}
}
