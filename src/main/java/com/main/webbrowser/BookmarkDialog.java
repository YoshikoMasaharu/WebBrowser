package com.main.webbrowser;

import javax.swing.JDialog;
import java.io.Serial;
import java.util.List;
import javax.swing.JList;
import javax.swing.DefaultListModel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;

public class BookmarkDialog extends JDialog {
	@Serial
	static final long serialVersionUID = 1L;
	
	public BookmarkDialog(BrowserFrame owner, BookmarkStore bookmarkStore, Runnable refreshFavoriteMenu) {
		super(owner, "お気に入りの整理", true);
		this.setSize(400, 300);
		this.setLocationRelativeTo(owner);
		
		DefaultListModel<Bookmark> model = new DefaultListModel<>();
		List<Bookmark> blist = bookmarkStore.getAll();
		
		for(Bookmark b : blist) {
			model.addElement(b);
		}
		
		this.add(new JScrollPane(new JList<>(model)), BorderLayout.CENTER);
	}
}
