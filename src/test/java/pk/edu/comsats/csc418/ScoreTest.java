package pk.edu.comsats.csc418;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ScoreTest {

    @Test
    void scoreOfFive() {
        assertEquals(5 * App.K + App.C, App.score(5));
    }

    @Test
    void scoreOfTwo() {
        assertEquals(2 * App.K + App.C, App.score(2));
    }

    @Test
    void scoreOfTen() {
        assertEquals(10 * App.K + App.C, App.score(10));
    }
}