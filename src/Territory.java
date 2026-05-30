import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import javax.swing.*;

/**
 * Represents a territory in game. A territory has a name, coordinates, units, 
 * a colour, neighbors, and associated GUI components (a button and a label). 
 * It provides functionality for interaction, such as setting properties, 
 * determining reachability, and simulating attacks.
 */
public class Territory {
	private String name; //name of territory
	private Territory[] neighbours; //array of neighbouring territories
	private int x; //x coordinate used for GUI components
	private int y; //y coordinate used for GUI components
	private int units; //number of units occupying the territory
	private int colour; //colour of player controlling the territory
	private JButton b; //button associated with the territory
	private JLabel l; //label displaying colour and units on gui
	
	/**
     * Default constructor that initializes a territory with default values.
     */
	public Territory( ) {
		this.name = "";
		this.units = 0;
		this.colour = 0;
	}
	
	/**
     * Constructs a territory based on data and sets up its GUI components.
     *
     * @param data a string containing territory data in the format: 
     *             "name;x;y;width;height"
     * @param f    the JFrame to which the button is added
     * @param bkg  the JLabel background to which the label is added
     */
	public Territory(String data, JFrame f, JLabel bkg) {
		String[] load = data.split(";");
		this.name = load[0];
		this.b = new JButton("");
		this.l = new JLabel("");
		b.setBounds(Integer.parseInt(load[1]), Integer.parseInt(load[2]), Integer.parseInt(load[3]), Integer.parseInt(load[4]));
		l.setBounds(Integer.parseInt(load[1]), Integer.parseInt(load[2]) + Integer.parseInt(load[4]), Integer.parseInt(load[3]), 38);
		b.setOpaque(false);
		b.setContentAreaFilled(false);
		b.setBorderPainted(false);
		x = Integer.parseInt(load[1]) + Integer.parseInt(load[3]);
		y = Integer.parseInt(load[2]) + Integer.parseInt(load[4]);
		l.setHorizontalAlignment(JLabel.CENTER);
		f.add(b);
		bkg.add(l);
		f.repaint();
		this.colour = 0;
		this.units = 0;
	}
	
	/**
     * Sets the neighbors of the territory using an array of all territories 
     * and a string defining the neighbors' indices.
     *
     * @param territories an array of all territories
     * @param data        a string containing the indices of neighboring territories separated by ;
     */
	public void setNeighbours(Territory[] territories, String data) {
		String[] load = data.split(";");
		neighbours = new Territory[load.length];
		for (int i = 0; i < load.length; ++i) {
			neighbours[i] = territories[Integer.parseInt(load[i])];
		}
	}
	
	/**
     * Updates the label text of JLabel to reflect the current colour and units of the territory.
     */
	public void setText() {
		String text = new String("<html>");
		switch(this.colour) {//zöld, kék, piros, sárga, fekete, fehér
		case 0:
			text += "ZÖLD";
			break;
		case 1:
			text += "KÉK";
			break;
		case 2:
			text += "PIROS";
			break;
		case 3:
			text += "SÁRGA";
			break;
		case 4:
			text += "FEKETE";
			break;
		case 5:
			text += "FEHÉR";
			break;
		}
		text += "\t" + String.valueOf(this.units) + "</html>";
		this.l.setText(text);
	}
	
	/**
     * Removes all mouse listeners from the territory's button.
     */
	public void removeListener() {
		MouseListener[] m = b.getMouseListeners();
		for (int i = 0; i < m.length; ++i) b.removeMouseListener(m[i]);
	}
	
	/**
     * Determines whether a given territory is a neighbour.
     *
     * @param t the territory to check
     * @return true if the given territory is a neighbour (in the neighbours array); false otherwise
     */
	public boolean isNeighbour(Territory t) {
		for (int i = 0; i < this.neighbours.length; ++i) {
			if (t == this.neighbours[i]) {
				return true;
			}
		}
		return false;
	}
	
	/**
     * @return the name of the territory
     */
	public String getName() {
		return this.name;
	}
	
	/**
     * @return the colour identifier of the territory
     */
	public int getColour() {
		return colour;
	}
	
	/**
     * @return the number of units in the territory
     */
	public int getUnits() {
		return units;
	}
	
	/**
     * @return the JButton associated with the territory
     */
	public JButton getJButton() {
		return b;
	}
	
	/**
     * @return the JLabel associated with the territory
     */
	public JLabel getJLabel() {
		return l;
	}
	
	/**
     * @return the x-coordinate of the territory
     */
	public int getX() {
		return x;
	}
	
	/**
     * @return the y-coordinate of the territory
     */
	public int getY() {
		return y;
	}
	
	/**
     * Sets the colour of the territory and updates its text.
     *
     * @param c the colour identifier to set
     */
	public void setColour(int c) {
		colour = c;
		setText();
	}
	
	/**
     * Sets the number of units in the territory and updates its text.
     *
     * @param u the number of units to set
     */
	public void setUnits(int u) {
		units = u;
		setText();
	}
	
	/**
     * Adds a specified number of units to the territory and updates its text.
     *
     * @param i the number of units to add
     */
	public void addUnits(int i) {
		units += i;
		setText();
	}
	
	/**
     * Retrieves all neighboring territories with a different color.
     *
     * @return an array of neighboring territories with a different color
     */
	public Territory[] getOpposingNeighbours() {
		Territory[] tmp = new Territory[neighbours.length];
		int amount = 0;
		for (Territory neighbour : neighbours) {
			if (neighbour.getColour() != colour) {
				tmp[amount] = neighbour;
				++amount;
			}
		}
		Territory[] ret = new Territory[amount];
		for (int i = 0; i < amount; ++i) {
			ret[i] = tmp[i];
		}
		return ret;
	}
	
	/**
     * Simulates an attack on another territory. Rolls dice for attackers and defenders
     * to determine the outcome of the battle.
     *
     * @param whom      the territory being attacked
     * @param attacking the number of attacking units
     * @param defending the number of defending units
     * @param r         a Random instance for rolling dice
     * @return the number of surviving attackers
     */
	public int attack(Territory whom, int attacking, int defending, Random r) {
		ArrayList<Integer> attackRolls = new ArrayList<Integer>();
		ArrayList<Integer> defenseRolls = new ArrayList<Integer>();
		int aliveAttackers = attacking;
		for (int i = 0; i < attacking; ++i) {
			attackRolls.add(r.nextInt(6) + 1);
		}
		for (int i = 0; i < defending; ++i) {
			defenseRolls.add(r.nextInt(6) + 1);
		}
		Collections.sort(attackRolls);
		Collections.sort(defenseRolls);
		int smaller = attacking;
		if (defending < attacking) {
			smaller = defending;
		}
		for (int i = 1; i <= smaller; ++i) {
			if (attackRolls.get(attackRolls.size() - i) > defenseRolls.get(defenseRolls.size() - 1)) {
				whom.addUnits(-1);
			}
			else {
				units -= 1;
				aliveAttackers--;
			}
		}
		setText();
		whom.setText();
		return aliveAttackers;
	}
	
	/**
     * Recursively finds all reachable territories of the same color and adds them 
     * to the provided list.
     *
     * @param prev the list of previously visited territories
     */
	public void getReachable(ArrayList<Territory> prev) {
		if (!prev.contains(this)) {
			prev.add(this);
		}
		for (int i = 0; i < neighbours.length; ++i) {
			if (this.colour == neighbours[i].getColour() && !prev.contains(neighbours[i])) {
				neighbours[i].getReachable(prev);
			}
		}
	}
	
	/**
     * Converts the territory's units and color to a string representation.
     *
     * @return a string representation of the territory's units and color
     */
	public String toString() {
		return String.valueOf(units) + ";" + String.valueOf(colour);
	}
}
