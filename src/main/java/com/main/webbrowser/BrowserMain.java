package com.main.webbrowser;

import java.util.List;
import java.util.LinkedHashMap;
import java.awt.event.*;
import java.awt.*;
import java.io.*;

import me.friwi.jcefmaven.*;

import org.cef.handler.CefKeyboardHandler.CefKeyEvent;
import org.cef.misc.BoolRef;
import org.cef.handler.CefKeyboardHandlerAdapter;

public class BrowserMain {

	public static void main(String[] args) throws UnsupportedPlatformException,
						CefInitializationException, IOException, InterruptedException {
		boolean useOsr = false;
		BrowserFrame frame = new BrowserFrame(UrlUtil.GOOGLE_URL, useOsr, false, args);
		System.getProperty("user.home");
	}
}