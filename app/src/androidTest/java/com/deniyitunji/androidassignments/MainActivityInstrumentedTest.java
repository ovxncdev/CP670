package com.deniyitunji.androidassignments;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

@RunWith(AndroidJUnit4.class)
public class MainActivityInstrumentedTest {

    @Test
    public void startChatButtonExists() {
        ActivityScenario.launch(MainActivity.class);
        onView(withId(R.id.startChatButton)).check(matches(isDisplayed()));
    }

    @Test
    public void clickStartChatOpensChatWindow() {
        ActivityScenario.launch(MainActivity.class);
        onView(withId(R.id.startChatButton)).perform(click());
        onView(withId(R.id.chatEditText)).check(matches(isDisplayed()));
        onView(withId(R.id.sendButton)).check(matches(isDisplayed()));
    }

    @Test
    public void sendingMessageClearsEditText() {
        ActivityScenario.launch(MainActivity.class);
        onView(withId(R.id.startChatButton)).perform(click());
        onView(withId(R.id.chatEditText)).perform(typeText("Hello world"), closeSoftKeyboard());
        onView(withId(R.id.sendButton)).perform(click());
        onView(withId(R.id.chatEditText)).check(matches(withText("")));
    }
}