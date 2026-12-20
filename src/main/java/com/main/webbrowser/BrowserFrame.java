package com.main.webbrowser;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.Serial;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.JSeparator;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import org.cef.CefApp;
import org.cef.CefClient;
import org.cef.CefApp.CefAppState;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.browser.CefMessageRouter;
import org.cef.handler.CefDisplayHandlerAdapter;
import org.cef.handler.CefFocusHandlerAdapter;
import org.cef.handler.CefLifeSpanHandlerAdapter;
import org.cef.handler.CefLoadHandlerAdapter;

import me.friwi.jcefmaven.CefAppBuilder;
import me.friwi.jcefmaven.CefInitializationException;
import me.friwi.jcefmaven.MavenCefAppHandlerAdapter;
import me.friwi.jcefmaven.UnsupportedPlatformException;

public class BrowserFrame extends JFrame {
	@Serial
	static final long serialVersionUID = 1L;
	
	private final JMenuItem exitMenu = new JMenuItem("終了");
	private final JMenuItem newTabs = new JMenuItem("新しいタブ");
	private final JMenuItem closeTabs = new JMenuItem("タブを閉じる");
	private final JMenuItem reloadMenu = new JMenuItem("更新");
	private final JMenuItem versionInfo = new JMenuItem("バージョン情報");
	private final JMenuItem bookmarkDispose = new JMenuItem("お気に入りの整理");
	
	private final JButton back = new JButton("戻る");
	private final JButton forward = new JButton("進む");
	private final JButton reload = new JButton("更新");
	private final JButton openTabs = new JButton("新しいタブ");
	private final JButton bookmarkButton = new JButton("☆");
	
	private final JLabel statusBar = new JLabel();
	
	private final JMenu favoriteMenu = new JMenu("お気に入り(A)");
	
	private final JTabbedPane jTab = new JTabbedPane();
	private final Map<Component, BrowserTab> urls = new HashMap<>();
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
		
		registerClientHandlers();
		registerAddressBarListener();
		
		registerActions();
		
		addTab(startURL, false);
		
		JPopupMenu.setDefaultLightWeightPopupEnabled(false);
		this.setJMenuBar(createMenuBar());
		
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				exitApp();
			}
		});
		
		this.add(createToolBar(), BorderLayout.NORTH);
		this.add(createMainPanel(), BorderLayout.CENTER);
		this.setSize(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
		this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setVisible(true);
	}

	private void registerClientHandlers() {
		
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
					BrowserTab bt = null;
					
					for(Map.Entry<Component, BrowserTab> entry : urls.entrySet()) {
						CefBrowser cb = entry.getValue().browser();
						
						if(browser.equals(cb)) {
							compIndex = jTab.indexOfComponent(entry.getKey());
							bt = entry.getValue();
							break;
						}
					}
					if(compIndex == -1) return;
					jTab.setTitleAt(compIndex,text);
					
					if(bt.header() != null) bt.header().setTitle(text);
					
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
	}

	private void registerAddressBarListener() {
		address_.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String url = UrlUtil.toURL(address_.getText());
				
				if(url == null) {
					return;
				}else {
					currentBrowser().loadURL(url);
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
	}
	
	private void registerActions() {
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
	}
	
	private void exitApp() {
		CefApp.getInstance().dispose();
		dispose();
	}
	
	private void addTab(String url, boolean isNewTab) {
		final CefBrowser browser;
		final Component browserUI;
		
		boolean useOSR = false;
		boolean isTransparent = false;
		
		browser = client_.createBrowser(url, useOSR, isTransparent);
		browserUI = browser.getUIComponent();
		
		String title = isNewTab ? "新しいタブ" : "読み込み中...";
		
		final TabHeader header = new TabHeader(title, () -> closeTab(browserUI));
		
		final BrowserTab bt = new BrowserTab(browser, browserUI, header);
		urls.put(browserUI, bt);
		
		jTab.add("新しいタブ", browserUI);
		
		jTab.setTabComponentAt(jTab.indexOfComponent(browserUI), header);
		jTab.setSelectedComponent(browserUI);
	}
	
	private void closeTab(Component c) {
		final BrowserTab bt = urls.get(c);
		
		if(c == null || bt == null) return;
		jTab.remove(c);
		urls.remove(c);
		bt.browser().close(true);
		
		SwingUtilities.invokeLater(() -> {
			CefBrowser cefb = currentBrowser();
			
			if(cefb == null) return;
			cefb.setFocus(true);
		});
		
		if(urls.isEmpty()) {
			exitApp();
		}
	}
	
	private void openNewTab() {
		addTab(UrlUtil.GOOGLE_URL, true);
	}
	
	private CefBrowser currentBrowser() {
		final BrowserTab bt = urls.get(jTab.getSelectedComponent());
		
		if(bt == null) {
			return null;
		}else {
			return bt.browser();
		}
	}
	
	private String createTitle() {
		return " - " + Constants.APP_NAME;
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
	
	// メニューを作るメソッド
	private JMenuBar createMenuBar() {
		JMenuBar bar = new JMenuBar();
		
		final JMenu fileMenu = new JMenu("ファイル(F)");
		final JMenu editMenu = new JMenu("編集(E)");
		final JMenu viewMenu = new JMenu("表示(V)");
		final JMenu toolMenu = new JMenu("ツール(T)");
		final JMenu helpMenu = new JMenu("ヘルプ(H)");
		
		bar.add(fileMenu);
		bar.add(editMenu);
		bar.add(viewMenu);
		bar.add(favoriteMenu);
		bar.add(toolMenu);
		bar.add(helpMenu);
		
		fileMenu.add(newTabs);
		newTabs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, InputEvent.CTRL_DOWN_MASK));
		fileMenu.add(closeTabs);
		closeTabs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.CTRL_DOWN_MASK));
		fileMenu.addSeparator();
		fileMenu.add(exitMenu);
		viewMenu.add(reloadMenu);
		helpMenu.add(versionInfo);
		
		refreshFavoriteMenu();
		
		return bar;
	}
	
	private JPanel createMainPanel() {
		final JPanel panel = new JPanel(new BorderLayout());
		final JPanel gather = new JPanel(new BorderLayout());
		final JPanel statusbarpanel = new JPanel(new BorderLayout());
		final JPanel subPanel = new JPanel(new BorderLayout());
		
		statusBar.setPreferredSize(new Dimension(0, 20));
		
		subPanel.add(bookmarkButton);
		
		gather.add(address_, BorderLayout.CENTER);
		gather.add(subPanel, BorderLayout.EAST);
		
		statusbarpanel.add(statusBar);
		
		panel.add(gather, BorderLayout.NORTH);
		panel.add(jTab, BorderLayout.CENTER);
		panel.add(statusbarpanel, BorderLayout.SOUTH);
		
		return panel;
	}
	
	private JToolBar createToolBar() {
		final JToolBar toolBar = new JToolBar();
		
		back.setFocusable(false);
		forward.setFocusable(false);
		reload.setFocusable(false);
		openTabs.setFocusable(false);
		
		toolBar.add(back);
		toolBar.add(forward);
		toolBar.add(new JSeparator(SwingConstants.VERTICAL));
		toolBar.add(reload);
		toolBar.add(openTabs);
		
		toolBar.setFloatable(false);
		toolBar.setRollover(true);
		
		return toolBar;
	}
}