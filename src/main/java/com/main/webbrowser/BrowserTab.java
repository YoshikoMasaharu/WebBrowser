package com.main.webbrowser;

import org.cef.browser.CefBrowser;
import java.awt.Component;
import javax.swing.JLabel;

public record BrowserTab(CefBrowser browser, Component browserUI, JLabel titleLabel) {}
