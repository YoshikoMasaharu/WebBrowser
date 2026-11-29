package com.main.webbrowser;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.awt.event.*;
import java.awt.*;
import java.io.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import me.friwi.jcefmaven.*;
import org.cef.CefApp;
import org.cef.CefApp.CefAppState;
import org.cef.CefClient;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.browser.CefMessageRouter;
import org.cef.handler.CefDisplayHandlerAdapter;
import org.cef.handler.CefFocusHandlerAdapter;
import org.cef.handler.CefLoadHandlerAdapter;

public class BrowzerMain {
	static final String GOOGLE_URL = "https://www.google.com/?hl=ja&zx=1795964546836";
	static final String YOUTUBE_URL = "https://www.youtube.com/";

	public static void main(String[] args) throws UnsupportedPlatformException,
						CefInitializationException, IOException, InterruptedException {
		boolean useOsr = false;
		BrowserFrame frame = new BrowserFrame(GOOGLE_URL, useOsr, false, args);
	}
}

class BrowserFrame extends JFrame {
	@Serial
	static final long serialVersionUID = 1L;
	
	private final JPanel panel;
	private final JPanel toolpanel;
	private final JPanel gather;
	private final JPanel statusbarpanel;
	
	private final JMenuBar menulist;
	
	private final JMenuItem exitMenu = new JMenuItem("終了");
	private final JMenuItem reloadMenu = new JMenuItem("更新");
	private final JMenuItem versionInfo = new JMenuItem("バージョン情報");
	
	private final JButton back = new JButton("←");
	private final JButton forward = new JButton("→");
	private final JButton reload = new JButton("reload");
	
	private final JLabel statusBar = new JLabel();
	
	private final JTextField address_;
	private final CefApp cefApp_;
	private final CefClient client_;
	private final CefBrowser browser_;
	private final Component browerUI_;
	private boolean browserFocus_ = true;
	
	public BrowserFrame(String startURL, boolean useOSR, boolean isTransparent, String[] args)
			throws UnsupportedPlatformException, CefInitializationException, IOException, InterruptedException {
		
		CefAppBuilder builder = new CefAppBuilder();
		
		builder.getCefSettings().windowless_rendering_enabled = useOSR;
		
		builder.setAppHandler(new MavenCefAppHandlerAdapter() {
			@Override
			public void stateHasChanged(org.cef.CefApp.CefAppState state) {
				if(state == CefAppState.TERMINATED) System.exit(0);
			}
		});
		
		if(args.length > 0) {
			builder.addJcefArgs(args);
		}
		
		cefApp_ = builder.build();
		client_ = cefApp_.createClient();
		CefMessageRouter msgRouter = CefMessageRouter.create();
		client_.addMessageRouter(msgRouter);
		
		browser_ = client_.createBrowser(startURL, useOSR, isTransparent);
		browerUI_ = browser_.getUIComponent();
		
		address_ = new JTextField(startURL, 100);
		address_.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String url = toURL(address_.getText());
				
				if(url == null) {
					return;
				}else {
					browser_.loadURL(url);
				}
			}
		});
		
		client_.addDisplayHandler(new CefDisplayHandlerAdapter() {
			@Override
			public void onAddressChange(CefBrowser browser, CefFrame frame, String url) {
				SwingUtilities.invokeLater(() -> {
					address_.setText(url);
				});
			}
			
			@Override
			public void onTitleChange(CefBrowser browser, String text) {
				SwingUtilities.invokeLater(() -> {
					BrowserFrame.this.setTitle(text + " - Original InternetSurfing");
				});
			}
			
			@Override
			public void onStatusMessage(CefBrowser browser, String value) {
				SwingUtilities.invokeLater(() -> {
					statusBar.setText(value);
				});
			}
		});
		
		address_.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				if(!browserFocus_) return;
				browserFocus_ = false;
				KeyboardFocusManager.getCurrentKeyboardFocusManager().clearGlobalFocusOwner();
				address_.requestFocus();
			}
		});
		
		client_.addFocusHandler(new CefFocusHandlerAdapter() {
			@Override
			public void onGotFocus(CefBrowser browser) {
				if(browserFocus_) return;
				browserFocus_ = true;
				KeyboardFocusManager.getCurrentKeyboardFocusManager().clearGlobalFocusOwner();
				browser.setFocus(true);
			}
			
			@Override
			public void onTakeFocus(CefBrowser browser, boolean next) {
				browserFocus_ = false;
			}
		});
		
		client_.addLoadHandler(new CefLoadHandlerAdapter() {
			@Override
			public void onLoadingStateChange(
					CefBrowser browser,
					boolean isLoading,
					boolean canGoBack,
					boolean canGoForward) {
				SwingUtilities.invokeLater(() -> {
					back.setEnabled(canGoBack);
					forward.setEnabled(canGoForward);
					
					if(isLoading) {
						statusBar.setText("読み込み中...");
					}else {
						statusBar.setText(" ");
					}
				});
			}
		});
		
		back.addActionListener(e -> {
			if(browser_.canGoBack()) {
				browser_.goBack();
			}
		});
		
		forward.addActionListener(e -> {
			if(browser_.canGoForward()) {
				browser_.goForward();
			}
		});
		
		reload.addActionListener(e -> {
			browser_.reload();
		});
		
		exitMenu.addActionListener(e -> {
			exitApp();
		});
		
		reloadMenu.addActionListener(e -> {
			browser_.reload();
		});
		
		versionInfo.addActionListener(e -> {
			JOptionPane.showMessageDialog(BrowserFrame.this, "VERSION: DEMO", "バージョン情報",
					JOptionPane.INFORMATION_MESSAGE);
		});
		
		JPopupMenu.setDefaultLightWeightPopupEnabled(false);
		menulist = new JMenuBar();
		JMenu fileMenu = new JMenu("ファイル(F)");
		JMenu editMenu = new JMenu("編集(E)");
		JMenu viewMenu = new JMenu("表示(V)");
		JMenu favoriteMenu = new JMenu("お気に入り(A)");
		JMenu toolsMenu = new JMenu("ツール(T)");
		JMenu helpMenu = new JMenu("ヘルプ(H)");
		
		menulist.add(fileMenu);
		menulist.add(editMenu);
		menulist.add(viewMenu);
		menulist.add(favoriteMenu);
		menulist.add(toolsMenu);
		menulist.add(helpMenu);
		
		this.setJMenuBar(menulist);
		
		fileMenu.add(exitMenu);
		viewMenu.add(reloadMenu);
		helpMenu.add(versionInfo);
		
		statusBar.setPreferredSize(getPreferredSize());
		
		panel = new JPanel();
		toolpanel = new JPanel();
		gather = new JPanel();
		statusbarpanel = new JPanel();
		
		panel.setLayout(new BorderLayout());
		gather.setLayout(new BorderLayout());
		statusbarpanel.setLayout(new BorderLayout());
		
		toolpanel.add(back);
		toolpanel.add(forward);
		toolpanel.add(reload);
		
		gather.add(toolpanel, BorderLayout.WEST);
		gather.add(address_, BorderLayout.CENTER);
		
		statusbarpanel.add(statusBar);
		
		panel.add(gather, BorderLayout.NORTH);
		panel.add(browerUI_, BorderLayout.CENTER);
		panel.add(statusbarpanel, BorderLayout.SOUTH);
		
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				exitApp();
			}
		});
		
		this.add(panel, BorderLayout.CENTER);
		this.setSize(800, 600);
		this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setVisible(true);
	}
	
	private void exitApp() {
		CefApp.getInstance().dispose();
		dispose();
	}
	
	private String toURL(String url) {
		String googleUrl = "https://www.google.com/search?q=";
		String str = url.trim();
		String adjust;
		
		if(str.isEmpty()) {
			return null;
		}else if(str.contains(" ")) {
			adjust = googleUrl + urlEncoder(str);
		}else if(str.startsWith("https://") || str.startsWith("http://")) {
			adjust = str;
		}else if(str.contains(".") || str.startsWith("localhost")) {
			if(str.startsWith("localhost")) {
				adjust = "http://" + str;
			}else {
				adjust = "https://" + str;
			}
		}else {
			adjust = googleUrl + urlEncoder(str);
		}
		
		return adjust;
	}
	
	private String urlEncoder(String url) {
		String encodeURL = URLEncoder.encode(url, StandardCharsets.UTF_8);
		return encodeURL;
	}
}
