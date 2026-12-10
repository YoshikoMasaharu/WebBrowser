package com.main.webbrowser;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;

public class BookmarkStore {
	private final Map<String, Bookmark> bookmarks = new LinkedHashMap<>();
	
	public boolean addBookmark(String title, String url) {
		Bookmark bookmark = new Bookmark(title, url);
		boolean isPut = false;
		
		if(bookmarks.putIfAbsent(url, bookmark) == null) isPut = true;
		
		return isPut;
	}
	
	public List<Bookmark> getAll() {
		return List.copyOf(bookmarks.values());
	}
}
