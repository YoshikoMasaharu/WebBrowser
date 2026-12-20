package com.main.webbrowser;

import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

import java.awt.Font;
import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import me.friwi.jcefmaven.CefInitializationException;
import me.friwi.jcefmaven.UnsupportedPlatformException;

public class BrowserMain {

	public static void main(String[] args) throws UnsupportedPlatformException,
						CefInitializationException, IOException, InterruptedException {
		try {
			MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
			UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
		}catch(Exception e) {
			e.printStackTrace();
		}
		
		applyGlobalFont();
		
		boolean useOsr = false;
		BrowserFrame frame = new BrowserFrame(UrlUtil.GOOGLE_URL, useOsr, false, args);
	}
	
	private static void applyGlobalFont() {
		Enumeration<Object> uiKeys = UIManager.getDefaults().keys();
		List<Object> list = Collections.list(uiKeys);
		Font font = new Font(Constants.UI_FONT_NAME, Font.PLAIN, Constants.UI_FONT_SIZE);
		FontUIResource fontUi = new FontUIResource(font);
		
		for(Object key : list) {
			if(UIManager.get(key) instanceof FontUIResource) {
				UIManager.put(key, fontUi);
			}
		}
	}
}