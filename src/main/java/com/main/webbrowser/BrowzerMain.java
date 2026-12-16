package com.main.webbrowser;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.InputEvent;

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
import org.cef.handler.CefKeyboardHandler.CefKeyEvent;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.misc.BoolRef;
import org.cef.handler.CefLifeSpanHandlerAdapter;
import org.cef.handler.CefKeyboardHandlerAdapter;

public class BrowzerMain {
	static final String GOOGLE_URL = "https://www.google.com/";
	static final String YOUTUBE_URL = "https://www.youtube.com/";

	public static void main(String[] args) throws UnsupportedPlatformException,
						CefInitializationException, IOException, InterruptedException {
		boolean useOsr = false;
		BrowserFrame frame = new BrowserFrame(GOOGLE_URL, useOsr, false, args);
		System.getProperty("user.home");
	}
}

class BrowserFrame extends JFrame {
	@Serial
	static final long serialVersionUID = 1L;
	
	private final JPanel panel;
	private final JPanel toolpanel;
	private final JPanel gather;
	private final JPanel statusbarpanel;
	private final JPanel subPanel;
	
	private final JMenuBar menulist;
	
	private final JMenuItem exitMenu = new JMenuItem("終了");
	private final JMenuItem newTabs = new JMenuItem("新しいタブ");
	private final JMenuItem closeTabs = new JMenuItem("タブを閉じる");
	private final JMenuItem reloadMenu = new JMenuItem("更新");
	private final JMenuItem versionInfo = new JMenuItem("バージョン情報");
	private final JMenuItem bookmarkDispose = new JMenuItem("お気に入りの整理");
	
	private final JButton back = new JButton("←");
	private final JButton forward = new JButton("→");
	private final JButton reload = new JButton("reload");
	private final JButton openTabs = new JButton("+");
	private final JButton bookmarkButton = new JButton("☆");
	
	private final JLabel statusBar = new JLabel();
	
	private final JMenu favoriteMenu = new JMenu("お気に入り(A)");
	
	private final JTabbedPane jTab = new JTabbedPane();
	private final Map<Component, CefBrowser> urlMap = new HashMap<>();
	private final Map<Component, JLabel> tabMap = new HashMap<>();
	private final BookmarkStore bookmarkStore = new BookmarkStore();
	
	private final JTextField address_;
	private final CefApp cefApp_;
	private final CefClient client_;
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
		
		address_ = new JTextField(startURL, 100);
		address_.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String url = toURL(address_.getText());
				
				if(url == null) {
					return;
				}else {
					currentBrowser().loadURL(url);
				}
			}
		});
		
		client_.addDisplayHandler(new CefDisplayHandlerAdapter() {
			@Override
			public void onAddressChange(CefBrowser browser, CefFrame frame, String url) {
				SwingUtilities.invokeLater(() -> {
					if(!browser.equals(currentBrowser())) return;
					address_.setText(url);
					updateBookmarkButton(url);
				});
			}
			
			@Override
			public void onTitleChange(CefBrowser browser, String text) {
				SwingUtilities.invokeLater(() -> {
					int compIndex = -1;
					Component tabComp = null;
					JLabel j;
					
					for(Map.Entry<Component, CefBrowser> entry : urlMap.entrySet()) {
						CefBrowser cb = entry.getValue();
						
						if(browser.equals(cb)) {
							compIndex = jTab.indexOfComponent(entry.getKey());
							tabComp = entry.getKey();
							break;
						}
					}
					if(compIndex == -1) return;
					jTab.setTitleAt(compIndex,text);
					
					j = tabMap.get(tabComp);
					if(j != null) j.setText(text);
					
					if(!browser.equals(currentBrowser())) return;
					BrowserFrame.this.setTitle(text + createTitle());
				});
			}
			
			@Override
			public void onStatusMessage(CefBrowser browser, String value) {
				if(!browser.equals(currentBrowser())) {
					return;
				}else {
					SwingUtilities.invokeLater(() -> {
					statusBar.setText(value);
					});
				}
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
		
		client_.addLifeSpanHandler(new CefLifeSpanHandlerAdapter() {
			@Override
			public boolean onBeforePopup(CefBrowser browser, CefFrame frame,
					String targetUrl, String targetFrame) {
				SwingUtilities.invokeLater(() -> {
					addTab(targetUrl, false);
					
				});
				return true;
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
				if(!browser.equals(currentBrowser())) {
					return;
				}else {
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
			}
		});
		
		back.addActionListener(e -> {
			if(currentBrowser().canGoBack()) {
				currentBrowser().goBack();
			}
		});
		
		forward.addActionListener(e -> {
			if(currentBrowser().canGoForward()) {
				currentBrowser().goForward();
			}
		});
		
		reload.addActionListener(e -> {
			currentBrowser().reload();
		});
		
		exitMenu.addActionListener(e -> {
			exitApp();
		});
		
		reloadMenu.addActionListener(e -> {
			currentBrowser().reload();
		});
		
		newTabs.addActionListener(e -> {
			openNewTab();
		});
		
		closeTabs.addActionListener(e -> {
			closeCurrentTab();
		});
		
		openTabs.addActionListener(e -> {
			openNewTab();
		});
		
		bookmarkDispose.addActionListener(e -> {
			new BookmarkDialog(BrowserFrame.this, bookmarkStore,
					() -> { refreshFavoriteMenu(); updateBookmarkButton(currentBrowser().getURL()); })
																						.setVisible(true);
		});
		
		versionInfo.addActionListener(e -> {
			JOptionPane.showMessageDialog(BrowserFrame.this, "VERSION: DEMO", "バージョン情報",
					JOptionPane.INFORMATION_MESSAGE);
		});
		
		bookmarkButton.addActionListener(e -> {
			String currentURL = currentBrowser().getURL();
			if(currentURL == null || currentURL.isEmpty()) return;
			if(bookmarkStore.isBookmarked(currentURL)) {
				bookmarkStore.removeBookmark(currentURL);
			}else {
				bookmarkStore.addBookmark(jTab.getTitleAt(jTab.getSelectedIndex()), currentURL);
			}
			
			refreshFavoriteMenu();
			updateBookmarkButton(currentURL);
		});
		
		jTab.addChangeListener(e -> {
			CefBrowser cb = currentBrowser();
			
			if(cb == null) return;
			String url = cb.getURL();
			updateBookmarkButton(url);
			address_.setText(url);
			back.setEnabled(cb.canGoBack());
			forward.setEnabled(cb.canGoForward());
			
			BrowserFrame.this.setTitle(jTab.getTitleAt(jTab.getSelectedIndex()) + createTitle());
			statusBar.setText(" ");
		});
		
		addTab(startURL, false);
		
		JPopupMenu.setDefaultLightWeightPopupEnabled(false);
		menulist = new JMenuBar();
		JMenu fileMenu = new JMenu("ファイル(F)");
		JMenu editMenu = new JMenu("編集(E)");
		JMenu viewMenu = new JMenu("表示(V)");
		JMenu toolsMenu = new JMenu("ツール(T)");
		JMenu helpMenu = new JMenu("ヘルプ(H)");
		
		menulist.add(fileMenu);
		menulist.add(editMenu);
		menulist.add(viewMenu);
		menulist.add(favoriteMenu);
		menulist.add(toolsMenu);
		menulist.add(helpMenu);
		
		refreshFavoriteMenu();
		
		this.setJMenuBar(menulist);
		
		fileMenu.add(newTabs);
		newTabs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, InputEvent.CTRL_DOWN_MASK));
		fileMenu.add(closeTabs);
		closeTabs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK));
		fileMenu.addSeparator();
		fileMenu.add(exitMenu);
		viewMenu.add(reloadMenu);
		helpMenu.add(versionInfo);
		
		statusBar.setPreferredSize(new Dimension(0, 20));
		
		panel = new JPanel();
		toolpanel = new JPanel();
		gather = new JPanel();
		statusbarpanel = new JPanel();
		subPanel = new JPanel();
		
		panel.setLayout(new BorderLayout());
		gather.setLayout(new BorderLayout());
		statusbarpanel.setLayout(new BorderLayout());
		subPanel.setLayout(new BorderLayout());
		
		toolpanel.add(back);
		toolpanel.add(forward);
		toolpanel.add(reload);
		toolpanel.add(openTabs);
		
		subPanel.add(bookmarkButton);
		
		gather.add(toolpanel, BorderLayout.WEST);
		gather.add(address_, BorderLayout.CENTER);
		gather.add(subPanel, BorderLayout.EAST);
		
		statusbarpanel.add(statusBar);
		
		panel.add(gather, BorderLayout.NORTH);
		panel.add(jTab, BorderLayout.CENTER);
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
	
	private void addTab(String url, boolean isNewTab) {
		final CefBrowser browser;
		final Component browserUI;
		final JLabel closeHeader;
		final JButton closeButton;
		final JPanel tabPanel;
		
		boolean useOSR = false;
		boolean isTransparent = false;
		
		browser = client_.createBrowser(url, useOSR, isTransparent);
		browserUI = browser.getUIComponent();
		
		urlMap.put(browserUI, browser);
		
		jTab.add("新しいタブ", browserUI);
		
		tabPanel = new JPanel(new BorderLayout());
		
		closeHeader = new JLabel();
		tabMap.put(browserUI, closeHeader);
		if(isNewTab) {
			closeHeader.setText("新しいタブ");
		}else {
			closeHeader.setText("読み込み中...");
		}

		closeButton = new JButton("×");
		
		tabPanel.add(closeHeader, BorderLayout.CENTER);
		tabPanel.add(closeButton, BorderLayout.EAST);
		
		jTab.setTabComponentAt(jTab.indexOfComponent(browserUI), tabPanel);
		jTab.setSelectedComponent(browserUI);
		
		closeButton.addActionListener(e -> {
			closeTab(browserUI);
		});
	}
	
	private void closeTab(Component c) {
		CefBrowser cb;
		
		cb = urlMap.get(c);
		
		if(c == null || cb == null) return;
		jTab.remove(c);
		urlMap.remove(c);
		tabMap.remove(c);
		cb.close(true);
		
		SwingUtilities.invokeLater(() -> {
			CefBrowser cefb = currentBrowser();
			
			if(cefb == null) return;
			cefb.setFocus(true);
		});
		
		if(urlMap.isEmpty()) {
			exitApp();
		}
	}
	
	private void openNewTab() {
		addTab(BrowzerMain.GOOGLE_URL, true);
	}
	
	private CefBrowser currentBrowser() {
		return urlMap.get(jTab.getSelectedComponent());
	}
	
	private String createTitle() {
		return " - Lathyrus Browser";
	}
	
	private void closeCurrentTab() {
		closeTab(jTab.getSelectedComponent());
	}
	
	private void refreshFavoriteMenu() {
		favoriteMenu.removeAll();
		favoriteMenu.add(bookmarkDispose);
		favoriteMenu.addSeparator();
		
		for(Bookmark b : bookmarkStore.getAll()) {
			JMenuItem item;
			String title = b.title();
			if(title == null || title.isBlank()) {
				item = new JMenuItem(b.url());
			}else {
				item = new JMenuItem(title);
			}
			
			item.addActionListener(e -> {
				currentBrowser().loadURL(b.url());
			});
			favoriteMenu.add(item);
		}
	}
	
	private void updateBookmarkButton(String url) {
			
		if(url != null && bookmarkStore.isBookmarked(url)) {
			bookmarkButton.setText("★");
		}else {
			bookmarkButton.setText("☆");
		}
	}
}