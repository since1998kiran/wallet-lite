package com.kiran.walletlite.ui.common;

import org.junit.Test;

import static org.junit.Assert.*;

public class EventTest {
    @Test
    public void getContentIfNotHandled_returnsContentFirstTime() {
        Event<String> event = new Event<>("test");

        String content = event.getContentIfNotHandled();

        assertEquals("test", content);
    }

    @Test
    public void getContentIfNotHandled_returnsNullSecondTime() {
        Event<String> event = new Event<>("test");
        event.getContentIfNotHandled();

        String content = event.getContentIfNotHandled();

        assertNull(content);
    }

    @Test
    public void peekContent_returnsContentWithoutMarkingHandled() {
        Event<String> event = new Event<>("test");

        String peeked = event.peekContent();
        String content = event.getContentIfNotHandled();

        assertEquals("test", peeked);
        assertEquals("test", content);
    }

    @Test
    public void hasBeenHandled_falseInitially() {
        Event<String> event = new Event<>("test");

        assertFalse(event.hasBeenHandled());
    }

    @Test
    public void hasBeenHandled_trueAfterGetContent() {
        Event<String> event = new Event<>("test");
        event.getContentIfNotHandled();

        assertTrue(event.hasBeenHandled());
    }
}