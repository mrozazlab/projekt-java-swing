package pl.wit.swing;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AppTest {

	@Test
	void verifyMaskTest() {
		App app = new App();
		String mask = "*.*";
		assertTrue(app.verifyMask(mask));
	}
	
	@Test
	void convertToUsableMaskTest() {
		App app = new App();
		String mask = "*.*";
		assertEquals("[A-Za-z0-9_@#-^]+"+"."+"[a-z]*",app.convertToUsableMask(mask));
	}

}
