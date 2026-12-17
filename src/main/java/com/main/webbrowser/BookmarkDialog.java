package com.main.webbrowser;

import javax.swing.JDialog;
import java.io.Serial;
import java.util.List;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JList;
import javax.swing.DefaultListModel;
import javax.swing.JScrollPane;
import javax.swing.JLabel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JButton;

public class BookmarkDialog extends JDialog {
	@Serial
	static final long serialVersionUID = 1L;
	
	public BookmarkDialog(BrowserFrame owner, BookmarkStore bookmarkStore, Runnable refreshFavoriteMenu) {
		super(owner, "お気に入りの整理", true);
		this.setSize(Constants.DIALOG_WIDTH, Constants.DIALOG_HEIGHT);
		this.setLocationRelativeTo(owner);
		
		JPanel compPanel1 = new JPanel(new BorderLayout());
		JPanel compPanel2 = new JPanel(new BorderLayout());
		JPanel compPanel3 = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JPanel buttonComp = new JPanel(new GridLayout(2, 2));
		JPanel informationPanel = new JPanel(new BorderLayout());
		JButton folderButton = new JButton("フォルダの作成(C)");
		JButton renameButton = new JButton("名前の変更(R)");
		JButton moveButton = new JButton("フォルダへ移動(M)");
		JButton deleteButton = new JButton("削除(D)");
		JButton exitButton = new JButton("閉じる(L)");
		JTextArea titleArea = new JTextArea();
		JTextArea urlArea = new JTextArea();
		JTextArea explainArea = new JTextArea();
		
		folderButton.setEnabled(false);
		renameButton.setEnabled(false);
		moveButton.setEnabled(false);
		
		explainArea.setEditable(false);
		explainArea.setLineWrap(true);
		explainArea.setWrapStyleWord(true);
		explainArea.setOpaque(false);
		explainArea.setText("ブックマークから削除するには、[削除]ボタンをクリックしてください。");
		
		titleArea.setEditable(false);
		Font titleFont = titleArea.getFont();
		titleArea.setFont(titleFont.deriveFont(Font.BOLD));
		urlArea.setEditable(false);
		titleArea.setBorder(BorderFactory.createLoweredBevelBorder());
		informationPanel.add(titleArea, BorderLayout.NORTH);
		informationPanel.add(urlArea);
		
		buttonComp.add(folderButton);
		buttonComp.add(renameButton);
		buttonComp.add(moveButton);
		buttonComp.add(deleteButton);
		
		compPanel1.add(compPanel2, BorderLayout.NORTH);
		compPanel1.add(informationPanel, BorderLayout.CENTER);
		
		compPanel2.add(explainArea, BorderLayout.NORTH);
		compPanel2.add(buttonComp, BorderLayout.CENTER);
		
		compPanel3.add(exitButton);
		
		exitButton.addActionListener(e -> {
			dispose();
		});
		
		this.add(compPanel1, BorderLayout.WEST);
		this.add(compPanel3, BorderLayout.SOUTH);
		
		DefaultListModel<Bookmark> model = new DefaultListModel<>();
		List<Bookmark> blist = bookmarkStore.getAll(); 
		
		for(Bookmark b : blist) {
			model.addElement(b);
		}
		
		DefaultListCellRenderer dlcr = new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index,
																	boolean isSelected, boolean cellHasFocus) {
				Component comp = super
						.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				
				Bookmark b = (Bookmark)value;
				String title;
				
				if(b.title() == null || b.title().isBlank()) {
					title = b.url();
				}else {
					title = b.title();
				}
				
				JLabel jLabelComp = (JLabel) comp;
				jLabelComp.setText(title);
				
				return jLabelComp;
			}
		};
		
		JList<Bookmark> jList = new JList<>(model);
		jList.setCellRenderer(dlcr);
		this.add(new JScrollPane(jList), BorderLayout.CENTER);
		
		deleteButton.addActionListener(e -> {
			for(Bookmark b : jList.getSelectedValuesList()) {
				bookmarkStore.removeBookmark(b.url());
				model.removeElement(b);
			}
			
			refreshFavoriteMenu.run();
		});
		
		jList.addListSelectionListener(e -> {
			if(e.getValueIsAdjusting()) return;
			Bookmark currentSite = jList.getSelectedValue();
			if(currentSite == null) {
				titleArea.setText("");
				urlArea.setText("");
				return;
			}
			if(currentSite.title() == null) {
				titleArea.setText(currentSite.url());
				urlArea.setText(currentSite.url());
				return;
			}
			
			titleArea.setText(currentSite.title());
			urlArea.setText(currentSite.url());
		});
	}
}
