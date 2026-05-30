import static org.junit.jupiter.api.Assertions.*;

import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Scanner;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.table.DefaultTableModel;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the GameLoop class, testing various game mechanics such as menu interactions, game state persistence, and gameplay actions.
 */
class GameLoopTest {
	JFrame f = new JFrame(); //the JFrame used by the tests

	/**
     * Sets up the testing environment before any test methods are run.
     * Copies a saved game state if necessary.
     * 
     * @throws Exception if there is an error during setup
     */
	@BeforeAll
	static void setUpBeforeClass() throws Exception {
		File oldSave = new File("saveData.xml");
		File savedSave = new File("./SavesForTests/savedSave.xml");
		if (!oldSave.exists()) {
			if (savedSave.exists()) {
				savedSave.delete();
			}
		return;
		}
		Files.copy(oldSave.toPath(), savedSave.toPath(), StandardCopyOption.REPLACE_EXISTING);
	}

	/**
     * Cleans up after all test methods have run, restoring original files.
     * 
     * @throws Exception if there is an error during cleanup
     */
	@AfterAll
	static void tearDownAfterClass() throws Exception {
		File oldSave = new File("saveData.xml");
		File savedSave = new File("./SavesForTests/savedSave.xml");
		if (savedSave.exists()) {
			Files.copy(savedSave.toPath(), oldSave.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
		else if (oldSave.exists()) {
			oldSave.delete();
		}
		if (savedSave.exists()) {
			savedSave.delete();
		}
	}
	
	/**
     * Tests opening the main menu.
     */
	@Test
	void menuTest0() {
		Menu.menu(null);
	}
	
	/**
     * Tests adding players and handles player overflow.
     */
	@Test
	void menuTest1() {
		JButton[] jb =  Menu.getJButtons();
		JLabel[] jl = Menu.getJLabels();
		assertEquals(3, Character.getNumericValue(jl[0].getText().charAt(jl[0].getText().length() - 1)));
		for (int i = 1; i <= 4; ++i) {
			clickOnButton(jb[3]);
			assertEquals(i % 4 + 3, Character.getNumericValue(jl[0].getText().charAt(jl[0].getText().length() - 1)));
		}
	}
	
	/**
     * Tests removing players and handles player underflow.
     */
	@Test
	void menuTest2() {
		JButton[] jb =  Menu.getJButtons();
		JLabel[] jl = Menu.getJLabels();
		assertEquals(3, Character.getNumericValue(jl[0].getText().charAt(jl[0].getText().length() - 1)));
		for (int i = 1; i <= 4; ++i) {
			clickOnButton(jb[2]);
			assertEquals((4 - i) % 4 + 3, Character.getNumericValue(jl[0].getText().charAt(jl[0].getText().length() - 1)));
		}
	}
	
	/**
     * Tests starting a game and then exiting back to the main menu.
     */
	@Test
	void menuTest3() {
		JButton[] jb =  Menu.getJButtons();
		clickOnButton(jb[0]);
		clickOnButton(SideMenu.getJButtons()[2]);
	}

	/**
     * Tests loading a saved game and ensures the saved state matches the expected state.
     * 
     * @throws IOException if there is an error loading the save file
     */
	@Test
	void GameTest00() throws IOException {
		loadSave(new File("./SavesForTests/0.xml"));
		assertTrue(assertGameState(new File("./SavesForTests/0.xml")));
	}
	
	/**
     * Tests saving the game, returning to the main menu, and reloading the game.
     * 
     * @throws IOException if there is an error saving or loading the game
     */
	@Test
	void GameTest01() throws IOException {
		clickOnButton(SideMenu.getJButtons()[1]);
		clickOnButton(SideMenu.getJButtons()[2]);
		clickOnButton(Menu.getJButtons()[1]);
		assertTrue(assertGameState(new File("./SavesForTests/0.xml")));
	}
	
	/**
     * Tests placing units on the first three territories, one for each player.
     * 
     * @throws IOException if there is an error during the test
     */
	@Test
	void GameTest02() throws IOException {
		for (int i = 0; i < 3; ++i) {
			clickOnButton(GameLoop.getTerritories()[i].getJButton());
		}
		assertTrue(assertGameState(new File("./SavesForTests/1.xml")));
	}
	
	 /**
     * Tests placing units on the second set of three territories, one for each player.
     * 
     * @throws IOException if there is an error during the test
     */
	@Test
	void GameTest03() throws IOException {
		for (int i = 3; i < 6; ++i) {
			clickOnButton(GameLoop.getTerritories()[i].getJButton());
		}
		assertTrue(assertGameState(new File("./SavesForTests/2.xml")));
	}
	
	/**
     * Tests loading a saved game state and ensures the loaded state matches the expected state.
     * 
     * @throws IOException if there is an error loading the save file
     */
	@Test
	void GameTest04() throws IOException {
		loadSave(new File("./SavesForTests/3.xml"));
		assertTrue(assertGameState(new File("./SavesForTests/3.xml")));
	}
	
	/**
     * Tests reinforcing the first three territories by one unit each.
     * 
     * @throws IOException if there is an error during the test
     */
	@Test
	void GameTest05() throws IOException {
		for (int i = 0; i < 3; ++i) {
			clickOnButton(GameLoop.getTerritories()[i].getJButton());
		}
		assertTrue(assertGameState(new File("./SavesForTests/4.xml")));
	}
	
	/**
     * Tests reinforcing the second set of three territories by one unit each.
     * 
     * @throws IOException if there is an error during the test
     */
	@Test
	void GameTest06() throws IOException {
		for (int i = 3; i < 6; ++i) {
			clickOnButton(GameLoop.getTerritories()[i].getJButton());
		}
		assertTrue(assertGameState(new File("./SavesForTests/5.xml")));
	}
	
	/**
     * Tests reinforcing the first three territories again, ensuring the behavior remains consistent.
     * 
     * @throws IOException if there is an error during the test
     */
	@Test
	void GameTest07() throws IOException {
		for (int i = 0; i < 3; ++i) {
			clickOnButton(GameLoop.getTerritories()[i].getJButton());
		}
		assertTrue(assertGameState(new File("./SavesForTests/6.xml")));
	}
	
	/**
     * Tests loading the game state from the first turn and checks if it matches the saved state.
     * 
     * @throws IOException if there is an error loading the save file
     */
	@Test
	void GameTest08() throws IOException {
		loadSave(new File("./SavesForTests/7.xml"));
		assertTrue(assertGameState(new File("./SavesForTests/7.xml")));
	}
	
	/**
     * Tests adding units to a specific territory 
     * and checks if the army amount is updated correctly and if phase is changed on running out of reinforcements correctly.
     * 
     * @throws IOException if there is an error during the test
     */
	@Test
	void GameTest09() throws IOException {
		Territory[] territories = GameLoop.getTerritories();
		assertEquals(0, GameLoop.getCurrentPlayer().getColour());
		assertEquals(4, GameLoop.getCurrentPlayer().getHeldUnits());
		assertEquals(3, territories[9].getUnits());
		clickOnButton(territories[9].getJButton());
		JComboBox<String> jcb = GameLoop.getDropDownMenu();
		jcb.setSelectedIndex(3);//empty, 0, 1, 2, 3, 4
		assertEquals(2, GameLoop.getCurrentPlayer().getHeldUnits());
		assertEquals(5, territories[9].getUnits());
		clickOnButton(territories[9].getJButton());
		jcb.setSelectedIndex(3);
		assertEquals(0, GameLoop.getCurrentPlayer().getHeldUnits());
		assertEquals(7, territories[9].getUnits());
		assertTrue(assertGameState(new File("./SavesForTests/8.xml")));
	}
	
	/**
     * Tests a capture and regrouping action by a player during their turn.
     */
	@Test
	void GameTest10() {
		Territory attacking = GameLoop.getTerritories()[9];
		Territory defending = attacking.getOpposingNeighbours()[0];
		JComboBox<String> jcb = GameLoop.getDropDownMenu();
		defending.setUnits(1);
		while (defending.getUnits() != 0) {
			attacking.addUnits(1);
			clickOnButton(attacking.getJButton());//select attacking
			jcb.setSelectedIndex(1);//select first neighbour as target
			jcb.setSelectedIndex(1);//select one unit as attacking
			jcb.setSelectedIndex(1);//select one unit as defending
		}
		jcb.setSelectedIndex(1);//select one unit as holding the territory
		assertTrue(GameLoop.getCurrentPlayer().getConquered());
		assertEquals(7, attacking.getUnits());
		assertEquals(attacking.getColour(), defending.getColour());
		assertEquals(1, defending.getUnits());
		JButton[] sideMenuButtons = SideMenu.getJButtons();
		clickOnButton(sideMenuButtons[0]);//end battle phase, start regrouping
		clickOnButton(attacking.getJButton());//select regrouping from where
		jcb.setSelectedItem(defending.getName());//select to where
		jcb.setSelectedIndex(3);//regroup 4 units
		assertEquals(4, attacking.getUnits());
		assertEquals(4, defending.getUnits());
		assertNotEquals(attacking.getColour(), GameLoop.getCurrentPlayer().getColour()); //turn should have ended
	}
	
	 /**
     * Tests cycling through turns and ensuring a player draws a card after conquering a territory.
     */
	@Test
	void GameTest11() {
		JButton[] sideMenuButtons = SideMenu.getJButtons();
		Territory[] territories = GameLoop.getTerritories();
		JComboBox<String> jcb = GameLoop.getDropDownMenu();
		clickOnButton(territories[1].getJButton());//select territory to reinforce
		jcb.setSelectedIndex(GameLoop.getCurrentPlayer().getHeldUnits() + 1);//use all reinforcements
		clickOnButton(sideMenuButtons[0]);//skip fighting
		clickOnButton(sideMenuButtons[0]);//skip regrouping
		clickOnButton(territories[2].getJButton());//select territory to reinforce
		jcb.setSelectedIndex(GameLoop.getCurrentPlayer().getHeldUnits() + 1);//use all reinforcements
		clickOnButton(sideMenuButtons[0]);//skip fighting
		clickOnButton(sideMenuButtons[0]);//skip regrouping
		assertEquals(1, GameLoop.getCurrentPlayer().getCards().size());//green conquered, and drew a card
	}
	
	/**
     * Tests loading a saved game with valid cards and exchanging them for reinforcement units.
     * 
     * @throws IOException if there is an error loading the save file
     */
	@Test
	void GameTest12() throws IOException {
		loadSave(new File("./SavesForTests/9.xml"));
		DefaultTableModel dtm = SideMenu.getTableModel();
		JButton[] sideMenuButtons = SideMenu.getJButtons();
		dtm.setValueAt(true, 0, 2);//select 2 cards (invalid)
		dtm.setValueAt(true, 1, 2);
		clickOnButton(sideMenuButtons[0]);
		assertTrue(assertGameState(new File("./SavesForTests/9.xml")));//nothing happens
		dtm.setValueAt(true, 2, 2);//select 2 more cards (invalid, you need 3)
		dtm.setValueAt(true, 3, 2);
		clickOnButton(sideMenuButtons[0]);
		assertTrue(assertGameState(new File("./SavesForTests/9.xml")));//nothing happens
		dtm.setValueAt(false, 3, 2);//unselect one, have them invalid (three of same or all differnet or a wildcard needed, 2 same, one different is)
		clickOnButton(sideMenuButtons[0]);
		assertTrue(assertGameState(new File("./SavesForTests/9.xml")));//nothing happens
		dtm.setValueAt(false, 0, 2);//making valid selection
		dtm.setValueAt(true, 3, 2);
		clickOnButton(sideMenuButtons[0]);
		assertTrue(assertGameState(new File("./SavesForTests/10.xml")));
	}
	
	/**
     * Tests a scenario where one player accumulates an overwhelming amount of units 
     * (for owning every territory and every continent - not a realistic gamestate) and wins.
     * 
     * @throws IOException if there is an error loading the save file
     */
	@Test
	void GameTest13() throws IOException {
		loadSave(new File("./SavesForTests/11.xml"));
		JButton[] sideMenuButtons = SideMenu.getJButtons();
		clickOnButton(sideMenuButtons[0]);
		assertEquals(38, GameLoop.getCurrentPlayer().getHeldUnits());
		clickOnButton(GameLoop.getTerritories()[0].getJButton());
		JComboBox<String> jcb = GameLoop.getDropDownMenu();
		jcb.setSelectedIndex(39);
		clickOnButton(sideMenuButtons[0]);
		clickOnButton(sideMenuButtons[0]);
		assertEquals("ZÖLD NYERT", Menu.getJLabels()[1].getText());
	}
	
	/**
     * Loads a game save file into the current game state.
     * 
     * @param fileToLoad the file to load into the game state
     * @throws IOException if there is an error loading the save file
     */
	void loadSave(File fileToLoad) throws IOException {
		File currentSave = new File("saveData.xml");
		Files.copy(fileToLoad.toPath(), currentSave.toPath(), StandardCopyOption.REPLACE_EXISTING);
		GameLoop.load(f);
	}
	
	/**
     * Simulates a button click by triggering the mouse pressed event on the specified button.
     * 
     * @param jb the JButton to simulate a click on
     */
	void clickOnButton(JButton jb) {
		jb.getMouseListeners()[0].mousePressed(
				new MouseEvent(jb, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, jb.getX() + 1, jb.getY() + 1, 1, false, MouseEvent.BUTTON1));
	}
	
	/**
     * Compares the current game state with the expected save state to ensure they match.
     * 
     * @param expected the expected save file to compare against
     * @return true if the game state matches the expected state, false otherwise
     * @throws IOException if there is an error reading the save files
     */
	boolean assertGameState(File expected) throws IOException {
		GameLoop.save();
		File actual = new File("saveData.xml");
		if (Files.size(expected.toPath()) != Files.size(actual.toPath())) {
			System.out.println("File sizes not matching");
			return false;
		}
		Scanner ex = new Scanner(new FileReader(expected));
		Scanner ac = new Scanner(new FileReader(actual));
		ex.useDelimiter("\n"); ac.useDelimiter("\n");
		while (ex.hasNext() && ac.hasNext()) {
			String e = ex.next(); String a = ac.next();
			if (!e.equals(a)) {
				System.out.println("The files are different.\nexpected line:\t" + e + "\n" + expected.toPath() + "\n" + "\nactual line:\t" + a);
				Files.copy(expected.toPath(), new File("./SavesForTests/expected.xml").toPath(), StandardCopyOption.REPLACE_EXISTING);
				Files.copy(actual.toPath(), new File("./SavesForTests/actual.xml").toPath(), StandardCopyOption.REPLACE_EXISTING);
				ex.close();
				ac.close();
				return false;
			}
		}
		if (ex.hasNext() || ac.hasNext()) {
			System.out.println("This should not happen.");
			ex.close();
			ac.close();
			return false;
		}
		ex.close();
		ac.close();
		return true;
	}
}
